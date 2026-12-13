use anyhow::{bail, Context, Result};
use eframe::egui;
use std::net::IpAddr;
use std::path::Path;
use std::time::Duration;
use tonic::transport::Endpoint;
use transferd_api::{
    auth::{resolve_token, AuthChannel},
    AccountServiceClient, AddContactRequest, ContactReply, Empty, FriendServiceClient,
    GetMessagesRequest, IdentityReply, MessageReply, MessageServiceClient, SafetyNumberReply,
    SendFileRequest, SendTextRequest, TransferReply, TransferServiceClient,
};

const DEFAULT_ENDPOINT: &str = "http://127.0.0.1:50051";
const MAX_FILE_BYTES: u64 = 200 * 1024 * 1024;
type UiResult<T> = std::result::Result<T, String>;

fn ui_error(error: anyhow::Error) -> String {
    format!("{error:#}")
}

#[derive(Clone)]
pub struct TransferDaemonClient {
    channel: AuthChannel,
}

impl TransferDaemonClient {
    async fn connect_local() -> Result<Self> {
        let address = std::env::var("CONTINUUM_TRANSFERD_ENDPOINT")
            .unwrap_or_else(|_| DEFAULT_ENDPOINT.to_string());
        let endpoint = validate_local_endpoint(&address)?
            .connect_timeout(Duration::from_secs(3))
            .timeout(Duration::from_secs(60));
        let token = resolve_token()
            .context("TransferDaemon authentication token not found; start TransferDaemon first")?;
        if token.len() != 64 || !token.bytes().all(|byte| byte.is_ascii_hexdigit()) {
            bail!("TransferDaemon token is not a valid 64-character hex token");
        }

        let channel = endpoint
            .connect()
            .await
            .context("Could not connect to TransferDaemon on the local machine")?;
        Ok(Self {
            channel: AuthChannel::new(channel, &token),
        })
    }

    async fn get_identity(&self) -> Result<IdentityReply> {
        Ok(AccountServiceClient::new(self.channel.clone())
            .get_identity(Empty {})
            .await
            .context("TransferDaemon identity request failed")?
            .into_inner())
    }

    async fn create_identity(&self, display_name: String) -> Result<String> {
        Ok(AccountServiceClient::new(self.channel.clone())
            .create_identity(transferd_api::CreateIdentityRequest { display_name })
            .await
            .context("Could not create TransferDaemon identity")?
            .into_inner()
            .phrase)
    }

    async fn get_contacts(&self) -> Result<Vec<ContactReply>> {
        Ok(FriendServiceClient::new(self.channel.clone())
            .get_contacts(Empty {})
            .await
            .context("TransferDaemon contact request failed")?
            .into_inner()
            .contacts)
    }

    async fn add_contact(
        &self,
        name: String,
        public_key: String,
        address: String,
    ) -> Result<ContactReply> {
        Ok(FriendServiceClient::new(self.channel.clone())
            .add_contact(AddContactRequest {
                name,
                public_key,
                address,
            })
            .await
            .context("Could not add TransferDaemon contact")?
            .into_inner())
    }

    async fn get_messages(&self, contact_id: String) -> Result<Vec<MessageReply>> {
        Ok(MessageServiceClient::new(self.channel.clone())
            .get_messages(GetMessagesRequest { contact_id })
            .await
            .context("TransferDaemon message request failed")?
            .into_inner()
            .messages)
    }

    async fn get_safety_number(&self, contact_id: String) -> Result<SafetyNumberReply> {
        Ok(FriendServiceClient::new(self.channel.clone())
            .get_safety_number(transferd_api::SafetyNumberRequest { contact_id })
            .await
            .context("TransferDaemon safety-number request failed")?
            .into_inner())
    }

    async fn send_text(&self, contact_id: String, text: String) -> Result<()> {
        MessageServiceClient::new(self.channel.clone())
            .send_text(SendTextRequest {
                contact_id,
                text,
                reply_to: String::new(),
            })
            .await
            .context("TransferDaemon could not queue the message")?;
        Ok(())
    }

    async fn send_file(&self, contact_id: String, path: String) -> Result<()> {
        let file_path = Path::new(&path);
        let metadata = std::fs::metadata(file_path).with_context(|| {
            format!("Could not read file metadata for '{}'", file_path.display())
        })?;
        if !metadata.is_file() {
            bail!("The selected path is not a regular file");
        }
        if metadata.len() > MAX_FILE_BYTES {
            bail!("TransferDaemon's current gRPC transfer API supports files up to 200 MiB");
        }
        let file_name = file_path
            .file_name()
            .and_then(|name| name.to_str())
            .context("The selected file name is not valid UTF-8")?
            .to_string();
        let canonical_path = std::fs::canonicalize(file_path)
            .with_context(|| format!("Could not resolve file path '{}'", file_path.display()))?;

        TransferServiceClient::new(self.channel.clone())
            .send_file(SendFileRequest {
                contact_id,
                file_path: canonical_path.to_string_lossy().into_owned(),
                file_name,
                file_size: metadata.len(),
                mime_type: mime_type(file_path),
            })
            .await
            .context("TransferDaemon could not queue the file")?;
        Ok(())
    }

    async fn get_transfers(&self) -> Result<Vec<TransferReply>> {
        Ok(TransferServiceClient::new(self.channel.clone())
            .get_transfers(Empty {})
            .await
            .context("TransferDaemon transfer-status request failed")?
            .into_inner()
            .transfers)
    }
}

fn validate_local_endpoint(address: &str) -> Result<Endpoint> {
    let address = address.trim();
    let uri = if address.contains("://") {
        address.to_string()
    } else {
        format!("http://{address}")
    };
    let endpoint = Endpoint::from_shared(uri).context("Invalid TransferDaemon endpoint")?;
    let uri = endpoint.uri();
    if uri.scheme_str() != Some("http")
        || !matches!(uri.path(), "" | "/")
        || uri.query().is_some()
        || uri
            .authority()
            .is_some_and(|authority| authority.as_str().contains('@'))
    {
        bail!("TransferDaemon gRPC must use a plain local HTTP endpoint");
    }
    let host = uri
        .host()
        .context("TransferDaemon endpoint must use a loopback IP address")?
        .trim_matches(['[', ']']);
    let ip = host
        .parse::<IpAddr>()
        .context("TransferDaemon endpoint must use a loopback IP address")?;
    if !ip.is_loopback() || uri.port_u16().is_none() {
        bail!("TransferDaemon gRPC is restricted to a loopback IP and explicit port");
    }
    Ok(endpoint)
}

fn mime_type(path: &Path) -> String {
    match path
        .extension()
        .and_then(|extension| extension.to_str())
        .unwrap_or("")
        .to_ascii_lowercase()
        .as_str()
    {
        "png" => "image/png".to_string(),
        "jpg" | "jpeg" => "image/jpeg".to_string(),
        "gif" => "image/gif".to_string(),
        "webp" => "image/webp".to_string(),
        "pdf" => "application/pdf".to_string(),
        "mp4" => "video/mp4".to_string(),
        "mov" => "video/quicktime".to_string(),
        "mp3" => "audio/mpeg".to_string(),
        "ogg" => "audio/ogg".to_string(),
        "txt" | "md" => "text/plain".to_string(),
        _ => "application/octet-stream".to_string(),
    }
}

enum TransferEvent {
    Connected(UiResult<(TransferDaemonClient, IdentityReply)>),
    Data(UiResult<(Vec<ContactReply>, Vec<TransferReply>)>),
    Conversation {
        contact_id: String,
        result: UiResult<(Vec<MessageReply>, SafetyNumberReply)>,
    },
    IdentityCreated(UiResult<(String, IdentityReply)>),
    ContactAdded(UiResult<ContactReply>),
    TextSent(UiResult<String>, String),
    Action(UiResult<String>),
}

pub struct TransferDaemonPanel {
    open: bool,
    client: Option<TransferDaemonClient>,
    identity: Option<IdentityReply>,
    contacts: Vec<ContactReply>,
    selected_contact: String,
    messages: Vec<MessageReply>,
    transfers: Vec<TransferReply>,
    safety_number: Option<SafetyNumberReply>,
    recovery_phrase: Option<String>,
    display_name: String,
    contact_name: String,
    contact_key: String,
    contact_address: String,
    message_text: String,
    file_path: String,
    status: String,
    error: Option<String>,
    busy: bool,
    event_tx: tokio::sync::mpsc::UnboundedSender<TransferEvent>,
    event_rx: tokio::sync::mpsc::UnboundedReceiver<TransferEvent>,
}

impl TransferDaemonPanel {
    pub fn new() -> Self {
        let (event_tx, event_rx) = tokio::sync::mpsc::unbounded_channel();
        Self {
            open: false,
            client: None,
            identity: None,
            contacts: Vec::new(),
            selected_contact: String::new(),
            messages: Vec::new(),
            transfers: Vec::new(),
            safety_number: None,
            recovery_phrase: None,
            display_name: "Continuum device".to_string(),
            contact_name: String::new(),
            contact_key: String::new(),
            contact_address: String::new(),
            message_text: String::new(),
            file_path: String::new(),
            status: "Connect to the local TransferDaemon service to get started.".to_string(),
            error: None,
            busy: false,
            event_tx,
            event_rx,
        }
    }

    pub fn open(&mut self) {
        self.open = true;
    }

    pub fn show(&mut self, ctx: &egui::Context) {
        self.poll_events();
        let mut open = self.open;
        if open {
            egui::Window::new("Files & Messages — TransferDaemon")
                .default_width(700.0)
                .open(&mut open)
                .show(ctx, |ui| self.render_contents(ui));
        }
        self.open = open;

        if let Some(phrase) = self.recovery_phrase.clone() {
            egui::Window::new("Save your TransferDaemon recovery phrase")
                .collapsible(false)
                .resizable(false)
                .show(ctx, |ui| {
                    ui.label("This phrase restores your TransferDaemon identity. Save it somewhere secure.");
                    ui.add_space(8.0);
                    ui.monospace(&phrase);
                    if ui.button("Copy recovery phrase").clicked() {
                        ui.ctx().copy_text(phrase.clone());
                    }
                    if ui.button("I saved it securely").clicked() {
                        self.recovery_phrase = None;
                    }
                });
        }
    }

    fn poll_events(&mut self) {
        while let Ok(event) = self.event_rx.try_recv() {
            match event {
                TransferEvent::Connected(result) => {
                    self.busy = false;
                    match result {
                        Ok((client, identity)) => {
                            self.status = "Connected to the local TransferDaemon service.".into();
                            self.error = None;
                            let has_identity = identity.has_identity;
                            self.client = Some(client);
                            self.identity = Some(identity);
                            if has_identity {
                                self.refresh_data();
                            }
                        }
                        Err(error) => {
                            self.client = None;
                            self.identity = None;
                            self.error = Some(error);
                        }
                    }
                }
                TransferEvent::Data(result) => match result {
                    Ok((contacts, transfers)) => {
                        let previous = self.selected_contact.clone();
                        self.contacts = contacts;
                        self.transfers = transfers;
                        if !self
                            .contacts
                            .iter()
                            .any(|contact| contact.id == self.selected_contact)
                        {
                            self.selected_contact = self
                                .contacts
                                .first()
                                .map(|contact| contact.id.clone())
                                .unwrap_or_default();
                        }
                        if previous != self.selected_contact && !self.selected_contact.is_empty() {
                            self.refresh_conversation();
                        }
                    }
                    Err(error) => self.error = Some(error),
                },
                TransferEvent::Conversation { contact_id, result } => {
                    if contact_id == self.selected_contact {
                        match result {
                            Ok((mut messages, safety_number)) => {
                                messages.reverse();
                                messages.truncate(100);
                                messages.reverse();
                                self.messages = messages;
                                self.safety_number = Some(safety_number);
                            }
                            Err(error) => self.error = Some(error),
                        }
                    }
                }
                TransferEvent::IdentityCreated(result) => {
                    self.busy = false;
                    match result {
                        Ok((phrase, identity)) => {
                            self.recovery_phrase = Some(phrase);
                            self.identity = Some(identity);
                            self.error = None;
                            self.status = "TransferDaemon identity created.".into();
                            self.refresh_data();
                        }
                        Err(error) => self.error = Some(error),
                    }
                }
                TransferEvent::ContactAdded(result) => {
                    self.busy = false;
                    match result {
                        Ok(contact) => {
                            self.selected_contact = contact.id;
                            self.messages.clear();
                            self.safety_number = None;
                            self.status = "TransferDaemon contact added.".into();
                            self.error = None;
                            self.refresh_data();
                            self.refresh_conversation();
                        }
                        Err(error) => self.error = Some(error),
                    }
                }
                TransferEvent::TextSent(result, sent_text) => {
                    self.busy = false;
                    match result {
                        Ok(status) => {
                            if self.message_text == sent_text {
                                self.message_text.clear();
                            }
                            self.status = status;
                            self.error = None;
                            self.refresh_data();
                            self.refresh_conversation();
                        }
                        Err(error) => self.error = Some(error),
                    }
                }
                TransferEvent::Action(result) => {
                    self.busy = false;
                    match result {
                        Ok(status) => {
                            self.status = status;
                            self.error = None;
                            self.refresh_data();
                            self.refresh_conversation();
                        }
                        Err(error) => self.error = Some(error),
                    }
                }
            }
        }
    }

    fn connect(&mut self) {
        self.busy = true;
        self.status = "Connecting to TransferDaemon...".into();
        self.error = None;
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = async {
                let client = TransferDaemonClient::connect_local().await?;
                let identity = client.get_identity().await?;
                Ok((client, identity))
            }
            .await
            .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::Connected(result));
        });
    }

    fn refresh_data(&self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = async {
                let contacts = client.get_contacts().await?;
                let transfers = client.get_transfers().await?;
                Ok((contacts, transfers))
            }
            .await
            .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::Data(result));
        });
    }

    fn refresh_conversation(&self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let contact_id = self.selected_contact.clone();
        if contact_id.is_empty() {
            return;
        }
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = async {
                let (messages, safety_number) = tokio::try_join!(
                    client.get_messages(contact_id.clone()),
                    client.get_safety_number(contact_id.clone())
                )?;
                Ok((messages, safety_number))
            }
            .await
            .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::Conversation { contact_id, result });
        });
    }

    fn create_identity(&mut self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let name = self.display_name.trim().to_string();
        if name.is_empty() || self.busy {
            return;
        }
        self.busy = true;
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = async {
                let phrase = client.create_identity(name).await?;
                let identity = client.get_identity().await?;
                Ok((phrase, identity))
            }
            .await
            .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::IdentityCreated(result));
        });
    }

    fn add_contact(&mut self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let name = self.contact_name.trim().to_string();
        let public_key = self.contact_key.trim().to_string();
        let address = self.contact_address.trim().to_string();
        if name.is_empty() || public_key.is_empty() || self.busy {
            return;
        }
        self.busy = true;
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = client
                .add_contact(name, public_key, address)
                .await
                .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::ContactAdded(result));
        });
    }

    fn send_text(&mut self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let text = self.message_text.trim().to_string();
        let contact_id = self.selected_contact.clone();
        if text.is_empty() || contact_id.is_empty() || self.busy {
            return;
        }
        self.busy = true;
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let sent_text = text.clone();
            let result = client
                .send_text(contact_id, text)
                .await
                .map(|()| "Message queued with TransferDaemon.".into())
                .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::TextSent(result, sent_text));
        });
    }

    fn send_file(&mut self) {
        let Some(client) = self.client.clone() else {
            return;
        };
        let path = self.file_path.trim().to_string();
        let contact_id = self.selected_contact.clone();
        if path.is_empty() || contact_id.is_empty() || self.busy {
            return;
        }
        self.busy = true;
        let event_tx = self.event_tx.clone();
        tokio::spawn(async move {
            let result = client
                .send_file(contact_id, path)
                .await
                .map(|()| "File queued with TransferDaemon.".into())
                .map_err(ui_error);
            let _ = event_tx.send(TransferEvent::Action(result));
        });
    }

    fn render_contents(&mut self, ui: &mut egui::Ui) {
        ui.label(&self.status);
        if let Some(error) = &self.error {
            ui.colored_label(egui::Color32::LIGHT_RED, error);
        }
        if self.busy {
            ui.add(egui::Spinner::new());
        }

        if self.client.is_none() {
            ui.label("TransferDaemon must be running locally. Continuum sends its token only to loopback.");
            if ui
                .add_enabled(!self.busy, egui::Button::new("Connect to TransferDaemon"))
                .clicked()
            {
                self.connect();
            }
            return;
        }

        let Some(identity) = self.identity.clone() else {
            return;
        };
        if !identity.has_identity {
            ui.separator();
            ui.heading("Set up this device");
            ui.label(
                "Create a TransferDaemon identity or use the TransferDaemon app to restore one.",
            );
            ui.text_edit_singleline(&mut self.display_name);
            if ui
                .add_enabled(
                    !self.busy && !self.display_name.trim().is_empty(),
                    egui::Button::new("Create TransferDaemon identity"),
                )
                .clicked()
            {
                self.create_identity();
            }
            return;
        }

        ui.horizontal(|ui| {
            ui.label(format!("Identity: {}", identity.display_name));
            if ui.small_button("Copy public key").clicked() {
                ui.ctx().copy_text(identity.public_key.clone());
            }
        });
        ui.label(
            egui::RichText::new(&identity.public_key)
                .monospace()
                .small(),
        );
        ui.label("Add the other device by its TransferDaemon public key; Continuum pairing credentials are separate.");
        ui.separator();

        egui::CollapsingHeader::new("Add a TransferDaemon contact").show(ui, |ui| {
            ui.label("Contact name");
            ui.text_edit_singleline(&mut self.contact_name);
            ui.label("TransferDaemon public key");
            ui.text_edit_singleline(&mut self.contact_key);
            ui.label("Optional direct address");
            ui.text_edit_singleline(&mut self.contact_address);
            if ui
                .add_enabled(
                    !self.busy
                        && !self.contact_name.trim().is_empty()
                        && !self.contact_key.trim().is_empty(),
                    egui::Button::new("Add contact"),
                )
                .clicked()
            {
                self.add_contact();
            }
        });

        let old_contact = self.selected_contact.clone();
        egui::ComboBox::from_label("Contact")
            .selected_text(
                self.contacts
                    .iter()
                    .find(|contact| contact.id == self.selected_contact)
                    .map(|contact| contact.name.as_str())
                    .unwrap_or("Select a TransferDaemon contact"),
            )
            .show_ui(ui, |ui| {
                for contact in &self.contacts {
                    ui.selectable_value(
                        &mut self.selected_contact,
                        contact.id.clone(),
                        format!(
                            "{}{}",
                            contact.name,
                            if contact.online { " (online)" } else { "" }
                        ),
                    );
                }
            });
        if old_contact != self.selected_contact {
            self.messages.clear();
            self.safety_number = None;
            self.refresh_conversation();
        }
        let selected = !self.selected_contact.is_empty();

        if let Some(safety) = &self.safety_number {
            if safety.verified {
                ui.colored_label(
                    egui::Color32::LIGHT_GREEN,
                    format!("Verified safety number: {}", safety.safety_number),
                );
            } else {
                ui.colored_label(
                    egui::Color32::YELLOW,
                    "This TransferDaemon contact is not verified yet; verify its safety number in TransferDaemon.",
                );
            }
        }

        ui.separator();
        ui.heading("Messages");
        egui::ScrollArea::vertical()
            .max_height(220.0)
            .show(ui, |ui| {
                if self.messages.is_empty() {
                    ui.label("No messages for this contact yet.");
                }
                for message in &self.messages {
                    let sender = if message.outbound { "You" } else { "Contact" };
                    if message.content_type == "text" {
                        ui.label(format!("{sender}: {}", message.text));
                    } else {
                        ui.label(format!(
                            "{sender}: file {} ({} bytes, {})",
                            message.file_name, message.file_size_bytes, message.status
                        ));
                    }
                }
            });
        ui.horizontal(|ui| {
            ui.add_enabled(
                selected && !self.busy,
                egui::TextEdit::singleline(&mut self.message_text).hint_text("Write a message"),
            );
            if ui
                .add_enabled(
                    selected && !self.busy && !self.message_text.trim().is_empty(),
                    egui::Button::new("Send"),
                )
                .clicked()
            {
                self.send_text();
            }
        });

        ui.separator();
        ui.horizontal(|ui| {
            ui.heading("File transfers");
            if ui.small_button("Refresh").clicked() {
                self.refresh_data();
            }
        });
        ui.label("Choose a file by entering its local path. TransferDaemon currently limits this API to 200 MiB per file.");
        ui.label(
            "TransferDaemon may retain the source path while an offline file transfer is queued.",
        );
        ui.horizontal(|ui| {
            ui.add_enabled(
                selected && !self.busy,
                egui::TextEdit::singleline(&mut self.file_path).hint_text("File path"),
            );
            if ui
                .add_enabled(
                    selected && !self.busy && !self.file_path.trim().is_empty(),
                    egui::Button::new("Send file"),
                )
                .clicked()
            {
                self.send_file();
            }
        });
        ui.label(format!("Received files: {}", downloads_dir().display()));
        for transfer in self.transfers.iter().take(8) {
            ui.label(format!(
                "{}: {}/{} bytes, {} lane(s), {} bit/s",
                transfer.file_name,
                transfer.transferred_bytes,
                transfer.size_bytes,
                transfer.lanes_active,
                transfer.bps
            ));
        }
    }
}

fn downloads_dir() -> std::path::PathBuf {
    if let Some(path) = std::env::var_os("TRANSFERD_DOWNLOADS_DIR") {
        return path.into();
    }
    std::env::var_os("TRANSFERD_DATA_DIR")
        .map(std::path::PathBuf::from)
        .or_else(dirs::data_local_dir)
        .unwrap_or_else(|| std::path::PathBuf::from("."))
        .join("transferdaemon")
        .join("downloads")
}

#[cfg(test)]
mod tests {
    use super::{mime_type, ui_error, validate_local_endpoint};
    use std::path::Path;

    #[test]
    fn ui_errors_include_the_underlying_cause() {
        let error = anyhow::anyhow!("connection refused")
            .context("Could not connect to TransferDaemon on the local machine");

        assert_eq!(
            ui_error(error),
            "Could not connect to TransferDaemon on the local machine: connection refused"
        );
    }

    #[test]
    fn ui_errors_include_grpc_status_details() {
        let error = anyhow::Error::new(tonic::Status::unimplemented(
            "daemon API does not support this request",
        ))
        .context("TransferDaemon identity request failed");

        let message = ui_error(error);
        assert!(message.contains("Unimplemented"));
        assert!(message.contains("daemon API does not support this request"));
    }

    #[test]
    fn transferd_endpoint_must_be_loopback_http() {
        assert!(validate_local_endpoint("http://127.0.0.1:50051").is_ok());
        assert!(validate_local_endpoint("http://[::1]:50051").is_ok());
        assert!(validate_local_endpoint("http://example.com:50051").is_err());
        assert!(validate_local_endpoint("http://0.0.0.0:50051").is_err());
        assert!(validate_local_endpoint("https://127.0.0.1:50051").is_err());
    }

    #[test]
    fn file_mime_type_is_derived_case_insensitively() {
        assert_eq!(mime_type(Path::new("image.PNG")), "image/png");
        assert_eq!(
            mime_type(Path::new("archive.bin")),
            "application/octet-stream"
        );
    }
}

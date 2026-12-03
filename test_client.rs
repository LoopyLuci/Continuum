use continuum_transport::client::connect_to_server;
use continuum_transport::config::ClientConfig;
use std::net::SocketAddr;

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let addr: SocketAddr = "127.0.0.1:4433".parse()?;
    let config = ClientConfig {
        server_addr: addr,
        ..Default::default()
    };
    
    println!("Connecting to server at {}...", addr);
    let conn = connect_to_server(&config).await?;
    println!("Connected! Session token: {:?}", conn.session_token);
    println!("Server info: {:?}", conn.server_info);
    
    Ok(())
}

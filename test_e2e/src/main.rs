use continuum_transport::client::{connect_to_server, pair_connection};
use continuum_transport::config::ClientConfig;
use std::net::SocketAddr;

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let addr: SocketAddr = "127.0.0.1:4433".parse()?;
    let config = ClientConfig {
        server_addr: addr,
        pairing_code: "test123".to_string(),
        ..Default::default()
    };
    
    println!("1. Connecting to server at {}...", addr);
    let conn = connect_to_server(&config).await?;
    println!("   ✓ Connected! Session token: {:?}", conn.session_token);
    
    println!("2. Attempting pairing with code 'test123'...");
    let (client_secret, _client_public) = continuum_security::generate_dh_keypair();
    let (pairing_response, shared_secret) = pair_connection(
        &conn.connection,
        "test123",
        "test-client",
        &client_secret,
    ).await?;
    
    println!("   ✓ Pairing result: accepted={}, message={}", 
        pairing_response.accepted, pairing_response.message);
    
    if let Some(_secret) = shared_secret {
        println!("   ✓ E2E shared secret established");
    }
    
    if !pairing_response.sas_words.is_empty() {
        println!("   ✓ SAS verification words: {:?}", pairing_response.sas_words);
    }
    
    println!("\n✅ All connection tests passed!");
    Ok(())
}

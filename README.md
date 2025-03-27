# 434-project
## Trushank, Cameron

This project will help show the difference between 3 common multiplayer game 
networking implementations:

### Client/Server
- There is a dedicated server that receives messages from clients, and sends back the state after each change to all clients.
- The client simply sends their desired movements to the server and awaits the new game state.

### Host-based peer to peer
- There is a dedicated host player that receives messages from guests, and sends back the state after each change to all guests.
- The host is a player, and has their own game state
- Guests connect to the host exactly the same as clients would the server

### Distributed Peer to Peer
- Each peer sends their movements to all other peers
- Peers are responsible for sending their direction to other players. Each player must keep their game state up to date based on other players direction.
- This implementation is likely to lead to de-sync

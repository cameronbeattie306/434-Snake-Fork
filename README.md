# 434-project: Snake!!
## Authors: Cameron  Beattie & Trushank Lakdawala 

This project aims to show the difference of latency and round trip time for 3 common multiplayer game 
networking implementations:

### Client/Server
- There is a dedicated server that receives messages from clients, and sends back the state after each change to all clients.
- The client simply sends their desired movements to the server and awaits the new game state.
- The server has to hold the synchronous job of the apples location
### Host-based peer to peer
- There is a dedicated host player that receives messages from guests, and sends back the state after each change to all 
guests.
- The host is a player, and has their own game state
- Guests connect to the host exactly the same as clients would the server

### Distributed Peer to Peer
- Each peer sends their movements to all other peers
- Peers are responsible for sending their direction to other players. Each player must keep their game state up to date
based on other players' direction.
- Each peer must also send the location of the "apple" to one another
- This implementation is likely to lead to de-sync

# Set-Up
## Javafx Install
Download the tar from
https://jdk.java.net/javafx21/

Once the tar is downloaded, untar it with 
```shell
tar -xvf file.tar.gz
```

Move this un-tarred directory to `src/main/java` and name it `javafx-sdk-21`.

## Compilation
Once the javafx module is in the correct location run make.

```shell
make
```
# Usage
## Client/Server
### Server
```shell
./run.sh server <port>
```
- The server will run without producing a playable game. This allows clients to connect to the server.
- The server automatically accepts connections from snakes.
### Client
```shell
./run.sh client <myPort> <serverIP> <serverPort>
```
- The client will run and produce a javafx window to display the state of the game.
- The server must be running when the client starts.
- Clients must not use the same port.

## Host Based Peer-to-Peer
### Host
```shell
./run.sh host <myPort>
```
- The host runs without requiring a connection from a guest.
- The host controls all state information and has a player.
- The host automatically accepts connections from snakes.

### Guest
```shell
./run.sh guest <myPort> <hostIP> <hostPort>
```
- The guest will run and produce a javafx window to display the state of the game.
- The host must be running when the guest starts.
- Guests must not use the same port.

## Distributed Peer-to-Peer
### Peer
```shell
./run.sh peer <myPort> <peer-1 ip> <peer-1 port> ... 
```
- Peers must provide IPs and Ports for all peers that will be connected to the system.
  - This is to reduce the complexity of connection.
- Peers control their own state, and only distribute their own location and direction of travel.

# Input Checking
# Characteristics And Limitations
## Client/Server
- There is a lot of network traffic. Sending the game board to all connected clients is very expensive.
- Clients have significantly less work to do, and are therefore very lightweight.
- Servers also allow for very easy consistency between clients, as the server does all logic other than rendering.
## Host-based Peer-to-Peer
- The same problem with the network load occurs with this implementation.
- The host must compute both state logic and their own display and controller logic. The host has the highest load.
- Guests have a significantly smaller load than the host.
- Similar to Client/Server, this implementation has consistency built in, as only 1 person is in charge of maintaining 
the state.
## Distributed Peer-to-Peer
- This architecture has the most complicated network code. 
- There is no built-in synchronization for this architecture. Each peer only sends their direction, location and apple position, so when
a peer receives from another they must perform the logic to move their own snake and all other snakes.
- When a snake eats an apple, the changes to the game state need to be propagated to all other peers.
This complicates the network code which causes de-syncing.

# Network Traffic 
## Client/Server
- When the client sends the server a message it sends along the system time in milliseconds. 
- Which then the server receives and compares it to the system time now which returns the rtt from client to server.
- Then the server gets the system time now in milliseconds it sends it to the client.
- The client then takes the given time and compares it to the system time now and then gives the rtt from server to client
## Host-based Peer-to-Peer
- The Host ack sending/receiving is exactly the same as Client/Sever since it extends the server. Yet the host does not send to itself
## Distributed Peer-to-Peer
- This architecture sends an ack everytime the peer sends an update for its directions.
- So it is always sending an ack to all the surrounding Peers. 
- It is then always accepting the acks from a listener from all peers and comparing system time in milliseconds now to get the RTT.

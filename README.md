# 434-project: Snake!!

## Authors: Cameron Beattie & Trushank Lakdawala

Using the classic arcade game Snake this project aims to show the difference of latency and round trip time for 3 common multiplayer game networking implementations:

### Client/Server

- There is a dedicated server that receives messages from clients, and sends back the state after each change to all clients.
- The client simply sends their desired movements to the server and awaits the new game state.
- The server has to hold the synchronous job of the apples location

### Host-based peer to peer

- There is a dedicated host player that receives messages from guests, and sends back the state after each change to all guests.
- The host is a player, and has their own game state
- Guests connect to the host exactly the same as clients would the server

### Distributed Peer to Peer

- Each peer sends their movements to all other peers
- Peers are responsible for sending their direction to other players. Each player must keep their game state up to date based on other players' direction.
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

Move this un-tarred directory to `src/` and name it `javafx-sdk-21`.

## Compilation

Once the javafx module is in the correct location run make (when using a linux machine) in the project directory.

```shell
make
```

To compile the project on windows, use the `./compile.PS1` script, and modify to match your version of java/javafx appropriately.

# Usage

Use the `./run.sh` script to run the program with command line arguments on Linux, or `./run.PS1` on Windows.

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

- Input checking for this program is interesting because each mode has different behaviour and requires different arguments.
- First we ensure there is at least 1 argument (local has no other command line args)
- When the mode is peer, we expect the following
  - at least 4 arguments: peer, my port, peerIP, peerPort
  - We check ports and IPs, which we will describe later.
  - We ensure there is the correct number of arguments ((args-2)%2 == 0)
    - this essentially just ensures there is correct IP port pairing.
- When the mode is client or guest, we expect the following:
  - 3 arguments: mode, my port, server/host IP, server/host port
- when the mode is host or server we expect the following:
  - 2 arguments: mode myIP

## Port Checking

- For each port, we ensure they have not been seen before (you cannot have duplicate ports in the program), and ports must be between 1024 and 65535.
- Because this works on both windows and the campus linux machines, we did not limit ports to between 30000 and 40000.

## IP checking

- We use InetAddress.getByName() to ensure the IP provided is reachable.
- When an invalid port and IP pair is given, the program's catch blocks catch the error and provide meaningfull error messages.

# Characteristic and Limitations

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
- At times with more than 2 players de-synchronization can become severe.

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
- Each peer always sends to one another when an apple is eaten and when an apple is created

# Program Architecture 
- We used Model View Controller as the style of design for this game as it the well known to us and effective at creating games like this.
### Model
- Handles the game state such as the grid, apple and snake positions. Using a shared GameStateModel interface
### View
- The view is done by View.java using JavaFX as it updates the model and redraws it after listening to updates
### Controller 
- Handles input from the user and updates the models direction
### Threading 
- Networking Threads
  - Receiving updates and listening to packets were threads that began at state of execution in every protocol.  
- Game Loop
  - To update logic, along with the game tick were done using a thread that ran a timer every .250 seconds
- JavaFX UI Thread
  - Thread called Platform.runLater() was used to sync updates to the view 


# Network Communication Protocol: User Datagram Protocol (UDP)
- All of the network traffic in this project uses UDP for low-latency communication
- The traffic being sent using UDP included: Snake Position + Directions, Apple Creation + Consumption, ACK receiving and sending 
- We use ByteBuffer in all the protocols to send all of our data. We used it because it would send data in a serialized compact binary form before being sent
- Making sure that our primitive data types were being sent in a binary format which makes it quite speedy for sending/receiving
# Successes & Challenges

## Client/Server

- As previously mentioned the heavy load on the server can sometimes cause lagging, but clients remain in sync and consistent.
- Although the server holds well with multiple players most of the time.
- The apple spawning synchronization with all players is more accurately displayed in this protocol.

## Host-based Peer-to-Peer

- The successes and challenges were quite similar to Client/Server because of the similar implementation.
- Although if the Host was a player it would have the issue of the player 1 handling a lot of work which would bog down performance for all.

## Distributed Peer-to-Peer

- The success of this protocol was that it worked for more than 2 players.
- Each player ended up sending position, direction and the apple's spawn location to all the other peer players.
- Although this caused numerous amounts of de-synchronization issues where snakes would not be in the same position on all screens.
- Sometimes snake directions would not be inputted as quickly.
- At times another apple would spawn in if a new player joined or the apple would disappear altogether making the game more like square instead of snake!

## Overall

- We believe we mostly successfully implemented and investigated these 3 architectures. We have a better understanding of the networking implications and know more about the difficulties of distributed peer to peer systems. With more time and more experience programming in these architectures, we believe we could fully complete the peer to peer implementation making use of synchronization strategies to maintain a consistent game state.

# Contributions

## Cameron Beattie

- Created the basic framework of the snake game
- Implemented Server/Client protocol
- Implemented Host file for Host/Guest protocol
- Created run.sh and Makefile for compilation
- Documented experimentation into graphs and report
- Pair programming with Trushank
- Testing for all 3 network implementations

## Trushank Lakdawala

- Implemented Distributed Peer-to-Peer implementation
- Implemented ack sending and receiving for all protocols
- Implemented CSV Logging for all protocols
- Documentation for README
- Pair programming with Cameron
- Testing for all 3 network implementations

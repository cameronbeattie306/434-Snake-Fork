# Performance
To evaluate performance of the three multiplayer network architectures we looked at, we measured the round-trip time 
(RTT), defined as the time from sending a packet to receiving an acknowledgment. We expected RTT to be higher for the 
Server and Host due to the larger amount of data being transmitted, while lower RTT was anticipated for Clients, Guests,
and Peers, which handle less data.

![RTT.png](RTT.png)
## Client Server Performance
### Server
- Server's average RTT was approximately **0.998ms** with 2 players.
- The server had to send the whole game board,
  which is approximately 4x40x40 (6400) bytes (4 bytes per cell on a 40x40 grid).
- Much of the servers working time is spent sending packets to all the clients, but the majority of the time is spent
  actually working with the data and modifying the game state.
    - This reduces the workload on clients, and ensures clients have an even and fair amount of 'work' to complete.
### Client
- Clients average RTT was **0.485ms**, which is 48% of the RTT time of the server.
- Clients only had to send their direction, and everything else was handled by the server.
## Host-Based Peer to Peer
### Host
- The host has a similar job to the server, but is also a 'playable program'. 
- It had a mean RTT of **1.045ms**, which is just 4.7% more than the server.
- The host did not send itself data, so it was sending to fewer clients. We played with two players.
### Guest
- The guest had an identical implementation to the client from client/server, and had an average RTT of **0.487ms**.

## Distributed Peer to Peer
- In this case, peers sent their snake direction and location to all other peers. Each peer was responsible for 
maintaining their own understanding of the state of the game.
  - This led to some interesting synchronization issues which will be talked about in the Readme.md.
- Peers sent their *location* along with their direction to reduce synchronization issues. Clients and Guests did not 
have this issue because the Server or Host kept track of their location.
- Overall, the mean RTT time from distributed peer to peer was **1.232ms** with 3 players after removing 
outliers caused on first packet.
- Interestingly, this is the highest RTT out of all the implementations. 
- We had to send when apples were eaten and created for this implementation to ensure all peers were notified of 
changes, and to prevent infinite apples.
- We are unsure why the RTT for this implementation was so high. Peers sent a limited amount of data compared to the 
host and server.

# Limitations
## Distributed Peer to Peer desync
- The distributed peer to peer implementation was quite difficult. There was nothing inherent to the architecture
that allowed for simple synchronization between players. Because of this, we ran into several issues that were either
solved, or left as a limitation.
  - For example, when an apple was eaten by one peer, the other peer would often re-add that apple to the system before 
  it knew it was eaten, which either resulted in duplicate apples, or additional apples.
    - To solve this we sent new packets specifically when apples were eaten or created. This implementation still has 
    bugs when apples are eaten. Sometimes a peer would eat an apple and tell other peers, but a race condition caused by 
    desync issues prevented that apple from entering the zeitgeist of the peers.
  - Another issue included non-aligned game clocks. Each peer had their own game clock
- These sync issues could be resolved with more advanced techniques such as using jitter to sync game clocks between 
peers, and by using a form of consistency checking.
  - This would result in losing some of the theoretical gains of distributed peer to peer (limited network traffic)
## Unprecise Timing
- The `System.currentTimeMillis()` call had limited precision. We could not record fractions of milliseconds, 
and therefore had a small amount of precision in our data. Most recorded RTT times were 0, 1, or 2 ms.

# Conclusion
- Host based peer to peer and client/server architectures were easiest to implement and resulted in low RTT on average.
- Distributed peer to peer had a poorer performance, and had many issues while implementing.
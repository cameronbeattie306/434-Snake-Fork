# Performance
- To guage performance of the 3 modes of multiplayer we looked at, we measured the time from sending a packet to 
- receiving the ack for that packet to get an estimate of RTT.
- We expect RTT to be high for the Server and Host as there is a large amount of data being sent. 
Meanwhile, we expect a shorter RTT for the client, guest, and peer due to the lower amount of data being sent.


![RTT.png](RTT.png)
### Client Server Performance
#### Client
- Clients average Send to Ack time was 4.58 ms.


## Limitations
- lack of complexity of data
- no better precision for ms
- 
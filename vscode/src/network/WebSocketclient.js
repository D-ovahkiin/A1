export const client = {}
const token = sessionStorage.getItem("token");
if (token !== null) {
    const socketUrl = `http://localhost:8080/imserver/${token}`;
    client.socket = new WebSocket(socketUrl);

    client.socket.onmessage = function (event) {
      //  console.log('===>Received Message:', event.data);
        if (client.receiver) {
            client.receiver(event.data);
        }
    }

    client.sendMessage = function (info) {
        if (!client.socket || client.socket.readyState !== WebSocket.OPEN) {
            console.log("WebSocket is not open");
            return;
        }
        const messageData = JSON.stringify(info);
        console.log(messageData);
        client.socket.send(messageData);
    };
}

export default client;
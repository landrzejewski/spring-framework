document.addEventListener('DOMContentLoaded', () => {

    const clientId = crypto.randomUUID();
    const privateClientId = crypto.randomUUID();
    const messages = document.getElementById('messages');
    const username = document.getElementById('username');
    const time = document.getElementById('time');
    const recipients = document.getElementById('recipients');
    const message = document.getElementById('message');
    const connectBtn = document.getElementById('connectBtn');
    const disconnectBtn = document.getElementById('disconnectBtn');
    const isVisibleBtn = document.getElementById('isVisibleBtn');
    const isBusyBtn = document.getElementById('isBusyBtn');
    const sendBtn = document.getElementById('sendBtn');

    const updateView = (isConnected) => {
        username.disabled = isConnected;
        recipients.disabled = !isConnected;
        message.disabled = !isConnected;
        if (isConnected) {
            messages.replaceChildren();
        }
        connectBtn.disabled = isConnected;
        disconnectBtn.disabled = !isConnected;
        sendBtn.disabled = !isConnected;
        isVisibleBtn.disabled = !isConnected;
        isBusyBtn.disabled = !isConnected;
    };

    let client = null;

    const connect = () => {
        if (!username.value) {
            return;
        }
        const socket = new WebSocket('/chat');
        client = Stomp.over(socket);
        client.connect({username: username.value, clientId, privateClientId}, onConnect);
    };

    const onConnect = () => {
        updateView(true);
        client.subscribe('/main', onMessage);
        client.subscribe('/private-' + privateClientId, onMessage);
        client.subscribe('/user-list', onUserListUpdated);
        client.subscribe('/time', onTimeUpdated);
        changeStatus();
    };

    const onTimeUpdated = (socketMessage) => {
        const message = JSON.parse(socketMessage.body);
        const timestamp = new Date(message.timestamp).toLocaleTimeString();
        time.textContent = 'Server time: ' + timestamp;
    };

    const onUserListUpdated = (socketMessage) => {
        const users = JSON.parse(socketMessage.body);
        const options = users
            .filter(user => user.clientId !== clientId)
            .map(user => new Option(
                `${user.username} (${user.clientId}) ${user.status.isBusy ? '- busy' : ''}`,
                user.clientId
            ));
        recipients.replaceChildren(...options);
    };

    const changeStatus = () => {
        const isVisible = !isVisibleBtn.checked;
        const isBusy = isBusyBtn.checked;
        client.send('/ws/user-status', {}, JSON.stringify({isVisible, isBusy}));
    };

    const onMessage = (chatMessage) => {
        const message = JSON.parse(chatMessage.body);
        const timestamp = new Date(message.timestamp).toLocaleTimeString();
        const paragraph = document.createElement('p');
        paragraph.textContent = `${timestamp} ${message.sender}: ${message.text}`;
        messages.appendChild(paragraph);
    };

    const disconnect = () => {
        updateView(false);
        client.disconnect();
    };

    const send = () => {
        const text = message.value;
        if (text) {
            const messageDto = {
                sender: username.value,
                recipients: Array.from(recipients.selectedOptions, option => option.value),
                text,
            };
            client.send('/ws/chat', {}, JSON.stringify(messageDto));
            message.value = '';
        }
    };

    updateView(false);
    connectBtn.addEventListener('click', connect);
    disconnectBtn.addEventListener('click', disconnect);
    sendBtn.addEventListener('click', send);
    isVisibleBtn.addEventListener('change', changeStatus);
    isBusyBtn.addEventListener('change', changeStatus);

});

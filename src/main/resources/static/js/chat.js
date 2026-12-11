document.addEventListener('DOMContentLoaded', () => {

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
    const chatControls = [recipients, message, sendBtn, isVisibleBtn, isBusyBtn];

    // isActive: the client is connecting, connected or reconnecting; isConnected: the STOMP session is up
    const updateView = (isActive, isConnected = isActive) => {
        username.disabled = isActive;
        connectBtn.disabled = isActive;
        disconnectBtn.disabled = !isActive;
        chatControls.forEach(control => control.disabled = !isConnected);
    };

    let client = null;
    // id assigned by the server on every (re)connect; other users address private messages to it
    let userId = null;

    const connect = () => {
        if (!username.value) {
            return;
        }
        messages.replaceChildren();
        client = new StompJs.Client({
            webSocketFactory: () => new WebSocket('/chat'),
            connectHeaders: {username: username.value},
            onConnect,
            onWebSocketClose,
            onStompError,
        });
        client.activate();
        updateView(true, false);
    };

    const onConnect = (frame) => {
        userId = frame.headers['user-name'];
        updateView(true);
        client.subscribe('/topic/main', onMessage);
        client.subscribe('/user/queue/messages', onMessage);
        client.subscribe('/topic/user-list', onUserListUpdated);
        client.subscribe('/user/queue/time', onTimeUpdated);
        changeStatus();
    };

    const onWebSocketClose = () => {
        if (client.active) {
            // the connection dropped and the client will reconnect on its own
            updateView(true, false);
        }
    };

    const onStompError = (frame) => console.error('STOMP error:', frame.headers.message, frame.body);

    const onTimeUpdated = (socketMessage) => {
        const message = JSON.parse(socketMessage.body);
        const timestamp = new Date(message.timestamp).toLocaleTimeString();
        time.textContent = 'Server time: ' + timestamp;
    };

    const onUserListUpdated = (socketMessage) => {
        const users = JSON.parse(socketMessage.body);
        const options = users
            .filter(user => user.principalName !== userId)
            .map(user => new Option(
                `${user.username} (${user.principalName}) ${user.status.isBusy ? '- busy' : ''}`,
                user.principalName
            ));
        recipients.replaceChildren(...options);
    };

    const changeStatus = () => {
        const isVisible = !isVisibleBtn.checked;
        const isBusy = isBusyBtn.checked;
        client.publish({destination: '/ws/user-status', body: JSON.stringify({isVisible, isBusy})});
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
        client.deactivate();
    };

    const send = () => {
        const text = message.value;
        if (text) {
            const messageDto = {
                recipients: Array.from(recipients.selectedOptions, option => option.value),
                text,
            };
            client.publish({destination: '/ws/chat', body: JSON.stringify(messageDto)});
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

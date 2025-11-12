import React, { useState } from 'react';

const Chat = ({ ws, messages }) => {
    const [input, setInput] = useState('');

    const sendMessage = (event) => {
        event.preventDefault();
        if (input && ws && ws.readyState === WebSocket.OPEN) {
            ws.send(input); // The backend will wrap this in a JSON object
            setInput('');
        }
    };

    return (
        <div>
            <div className="messages">
                {messages.map((msg, index) => (
                    <div key={index} className="message">{msg}</div>
                ))}
            </div>
            <form onSubmit={sendMessage} className="chat-input">
                <input
                    type="text"
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    placeholder="Type a message..."
                />
                <button type="submit">Send</button>
            </form>
        </div>
    );
};

export default Chat;
import React, { useState, useEffect, useRef } from 'react';
import './App.css';
import Chat from './components/Chat';
import FileTransfer from './components/FileTransfer';

function App() {
  const [messages, setMessages] = useState([]);
  const [clientId] = useState(Math.floor(new Date().getTime() / 1000));
  const [fileUpdateTrigger, setFileUpdateTrigger] = useState(0); // This will trigger file list refresh
  const ws = useRef(null);

  useEffect(() => {
    // Initialize WebSocket connection
    ws.current = new WebSocket(`ws://localhost:8000/ws/${clientId}`);

    ws.current.onopen = () => {
        console.log("WebSocket connected");
        // Send a join message
        const message = { type: "info", data: `User #${clientId} has joined the chat.` };
        ws.current.send(JSON.stringify(message));
    };

    ws.current.onclose = () => console.log("WebSocket disconnected");

    // This is the main message handler for the whole app
    ws.current.onmessage = (event) => {
        const message = JSON.parse(event.data);

        // Check the message type
        if (message.type === 'chat' || message.type === 'info') {
            const formattedMessage = message.type === 'chat'
                ? `User #${message.clientId}: ${message.data}`
                : `--- ${message.data} ---`;
            setMessages(prevMessages => [...prevMessages, formattedMessage]);
        } else if (message.type === 'file_update') {
            console.log("File update notification received!");
            // Increment the trigger to cause FileTransfer to re-fetch
            setFileUpdateTrigger(prev => prev + 1);
        }
    };

    // Cleanup on component unmount
    return () => {
        if (ws.current) {
            ws.current.close();
        }
    };
  }, [clientId]); // Effect runs once on component mount

  return (
    <div className="App">
      <h1>Distributed Chat & File Sharing</h1>
      <div className="container">
        <div className="chat-container">
          <h2>Chat Room</h2>
          {/* Pass the WebSocket instance and messages to the Chat component */}
          <Chat ws={ws.current} messages={messages} />
        </div>
        <div className="file-container">
          <h2>File Sharing</h2>
          {/* Pass the update trigger to the FileTransfer component */}
          <FileTransfer fileUpdateTrigger={fileUpdateTrigger} />
        </div>
      </div>
    </div>
  );
}

export default App;
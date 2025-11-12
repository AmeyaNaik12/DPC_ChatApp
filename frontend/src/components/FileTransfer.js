import React, { useState, useEffect } from 'react';
import axios from 'axios';

const API_URL = 'http://localhost:8000';

const FileTransfer = ({ fileUpdateTrigger }) => { // Accept the trigger prop
    const [selectedFile, setSelectedFile] = useState(null);
    const [fileList, setFileList] = useState([]);

    const fetchFiles = async () => {
        try {
            const response = await axios.get(`${API_URL}/files/`);
            setFileList(response.data.files);
        } catch (error) {
            console.error("Error fetching files:", error);
        }
    };

    // This useEffect now has a dependency on fileUpdateTrigger
    useEffect(() => {
        fetchFiles();
    }, [fileUpdateTrigger]); // It will re-run whenever the trigger changes

    const handleFileChange = (event) => {
        setSelectedFile(event.target.files[0]);
    };

    const handleUpload = async () => {
        if (!selectedFile) {
            alert("Please select a file first!");
            return;
        }

        const formData = new FormData();
        formData.append("file", selectedFile);

        try {
            await axios.post(`${API_URL}/upload/`, formData, {
                headers: {
                    'Content-Type': 'multipart/form-data'
                }
            });
            alert("File uploaded successfully!");
            setSelectedFile(null);
            document.getElementById('file-input').value = '';
            // No need to call fetchFiles() here anymore, the WebSocket notification will handle it
        } catch (error) {
            console.error("Error uploading file:", error);
            alert("File upload failed.");
        }
    };

    return (
        <div>
            <div className="file-input-group">
                <input id="file-input" type="file" onChange={handleFileChange} />
                <button onClick={handleUpload}>Upload</button>
            </div>

            <h3>Available Files:</h3>
            <ul>
                {fileList.length > 0 ? (
                    fileList.map((file, index) => (
                        <li key={index}>
                            <a href={`${API_URL}/files/${file}`} target="_blank" rel="noopener noreferrer">
                                {file}
                            </a>
                        </li>
                    ))
                ) : (
                    <p>No files available.</p>
                )}
            </ul>
        </div>
    );
};

export default FileTransfer;
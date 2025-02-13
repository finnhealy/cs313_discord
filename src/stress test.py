import socket
import threading
import time

# Server details
HOST = 'localhost'
PORT = 7

import socket
import threading
import time

# Server details
HOST = 'localhost'
PORT = 7

# Function to simulate a client
def client_thread(client_id):
    try:
        # Create a socket object
        client_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        
        # Connect to the server
        client_socket.connect((HOST, PORT))
        print(f"Client {client_id} connected to the server.")
        
        # Send messages to the server
        for i in range(10):  # Each client sends 10 messages
            message = f"Hello from client {client_id} - message {i+1}\n"  # Add newline for message termination
            client_socket.send(message.encode('utf-8'))
            print(f"Client {client_id} sent: {message.strip()}")
            
            # Wait for a response (if the server echoes messages)
            response = client_socket.recv(1024).decode('utf-8')
            if response:
                print(f"Client {client_id} received: {response.strip()}")
            
            time.sleep(1)  # Wait for 1 second between messages
        
        # Close the connection
        client_socket.close()
        print(f"Client {client_id} disconnected.")
    
    except Exception as e:
        print(f"Client {client_id} encountered an error: {e}")

# Number of clients to simulate
NUM_CLIENTS = 10

# Create and start client threads
threads = []
for i in range(NUM_CLIENTS):
    thread = threading.Thread(target=client_thread, args=(i+1,))
    threads.append(thread)
    thread.start()

# Wait for all threads to complete
for thread in threads:
    thread.join()

print("Stress test completed.")

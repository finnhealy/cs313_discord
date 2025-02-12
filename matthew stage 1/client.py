import socket

client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
portNum = int(input("Enter port: "))
client.connect(('localhost', portNum))

try:
    while True:
        userInput = input("You: ")
        client.sendall((userInput + '\n').encode('utf-8'))

        serverReply = client.recv(1024).decode('utf-8')
        print(f"Server: {serverReply}")

finally:
    client.close()

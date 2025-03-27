import socket
import sys
from pathlib import Path


def handleOutgoingFile(userInput, userID, clientSocket):
    try:
        filePath = Path(userInput[6:].strip())  # remove prefix of @file
        if not filePath.is_file(): # check file exists
            print(f"File not found: {filePath}")
            return

        fileName = Path(filePath).name # get file name
        clientSocket.sendall(f"{userID}:@file :{fileName}\n")
        print(f"{userID}:@file :{fileName}")

        fileSize = filePath.stat().st_size
        clientSocket.sendall(fileSize.to_bytes(8, 'big'))

        with open(filePath, 'rb') as fis:
            buffer = bytearray(4096)
            while (bytes_read := fis.readinto(buffer)) > 0:
                clientSocket.sendall(buffer[:bytes_read])

            clientSocket.sendall("")
    except Exception as e:
        print("I/O Error:", e)


def main():
    # validation of args?

    hostName = sys.argv[1]
    portNumber = int(sys.argv[2])

    try:
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as clientSocket: #socket.AF_INET = addressing, socket.SOCK_STREAM = TCP
            clientSocket.connect((hostName, portNumber))
            print(f"[SYSTEM]: Connected to {hostName}:{portNumber}")

            userID = input("Please enter your desired username: ")
            clientSocket.sendall((userID).encode())
            print("You have automatically been entered into chatroom 1")

            while True:
                clientSocket.settimeout(0.1)

                try:
                    server_message = clientSocket.recv(1024).decode()
                    if server_message:
                        print(server_message)
                except socket.timeout:
                    pass

                    # Read user input
                if sys.stdin in select.select([sys.stdin], [], [], 0)[0]:
                    userInput = sys.stdin.readline()
                    if userInput == "":
                        continue
                    if userInput:
                        if userInput.startswith("@file"):
                            handleOutgoingFile(userInput, userID, clientSocket)
                            continue
                        clientSocket.sendall(f"{userID}: {userInput}".encode())
                        if userInput == "exit":
                            clientSocket.close()
                            break

    except socket.gaierror as e:
        print(f"Unknown Host: {hostName} - {e}")
        sys.exit(1)
    except Exception as e:
        print("I/O Error", e)
        sys.exit(1)


if __name__ == "__main__":
    import select
    main()
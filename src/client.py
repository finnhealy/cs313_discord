import socket
import sys
from pathlib import Path
import termios



def main():
    # validation of args?

    hostName = sys.argv[1]
    portNumber = int(sys.argv[2])

    try:
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as clientSocket: #socket.AF_INET = addressing, socket.SOCK_STREAM = TCP
            clientSocket.connect((hostName, portNumber))
            print(f"[SYSTEM]: Connected to {hostName}:{portNumber}")

            userID = input("Please enter your desired username: ").strip()
            clientSocket.sendall((userID + "\n").encode())
            print("You have automatically been entered into chatroom 1")
            clientSocket.settimeout(0.1)
            while True:


                try:
                    server_message = clientSocket.recv(1024).decode()
                    if server_message:
                        print(server_message, end='')
                except socket.timeout:
                    pass

                    # Read user input
                if sys.stdin in select.select([sys.stdin], [], [], 0)[0]:
                    userInput = sys.stdin.readline()
                    if userInput == "":
                        continue
                    if userInput:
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
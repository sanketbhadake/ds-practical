import threading
import socket
import time
import datetime

# Send time to server
def startSendingTime(client):
    while True:
        try:
            current_time = str(datetime.datetime.now())
            client.send((current_time + "\n").encode())
            print("[SENT]", current_time)
            time.sleep(5)
        except:
            print("[SEND ERROR]")
            break

# Receive synchronized time
def startReceivingTime(client):
    while True:
        try:
            data = client.recv(1024).decode().strip()
            if not data:
                continue

            print("[RECEIVED RAW]", data)

            synced_time = datetime.datetime.fromisoformat(data)
            print("[SYNCED TIME]", synced_time)

        except:
            print("[PARSE ERROR]", data)

# Start client
def startClient(port=8080):
    client = socket.socket()
    client.connect(('127.0.0.1', port))

    print("[CLIENT CONNECTED]")

    threading.Thread(target=startSendingTime, args=(client,), daemon=True).start()
    threading.Thread(target=startReceivingTime, args=(client,), daemon=True).start()

    while True:
        time.sleep(1)

if __name__ == "__main__":
    startClient()
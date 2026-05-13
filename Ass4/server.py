import threading
import socket
import time
import datetime
from functools import reduce

client_data = {}
lock = threading.Lock()

# Receive time from clients
def startReceivingClockTime(conn, address):
    while True:
        try:
            data = conn.recv(1024).decode().strip()
            if not data:
                continue

            client_time = datetime.datetime.fromisoformat(data)
            time_diff = datetime.datetime.now() - client_time

            with lock:
                client_data[address] = {
                    "time_diff": time_diff,
                    "conn": conn
                }

            print(f"[UPDATED] {address} → {client_time}")

        except Exception as e:
            print(f"[ERROR RECEIVING {address}] {e}")
            break

# Accept clients
def startConnecting(server):
    while True:
        conn, addr = server.accept()
        address = f"{addr[0]}:{addr[1]}"
        print(f"[CONNECTED] {address}")

        thread = threading.Thread(
            target=startReceivingClockTime,
            args=(conn, address),
            daemon=True
        )
        thread.start()

# Calculate average time difference
def getAverageDiff():
    with lock:
        if len(client_data) == 0:
            return datetime.timedelta(0)

        diffs = [c["time_diff"] for c in client_data.values()]

    total = reduce(lambda x, y: x + y, diffs, datetime.timedelta(0))
    return total / len(diffs)

# Synchronize clocks
def synchronizeAllClocks():
    while True:
        time.sleep(5)

        with lock:
            if len(client_data) == 0:
                print("[NO CLIENTS]")
                continue

            avg_diff = getAverageDiff()
            print(f"[SYNC] Avg Diff = {avg_diff}")

            for addr, client in client_data.items():
                try:
                    synced_time = datetime.datetime.now() + avg_diff
                    client["conn"].send((str(synced_time) + "\n").encode())
                except:
                    print(f"[ERROR SENDING TO {addr}]")

# Start server
def startServer(port=8080):
    server = socket.socket()
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind(('', port))
    server.listen(5)

    print("[SERVER STARTED]")

    threading.Thread(target=startConnecting, args=(server,), daemon=True).start()
    threading.Thread(target=synchronizeAllClocks, daemon=True).start()

    while True:
        time.sleep(1)

if __name__ == "__main__":
    startServer()
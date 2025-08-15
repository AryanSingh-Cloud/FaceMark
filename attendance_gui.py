import tkinter as tk
from tkinter import ttk, messagebox
import cv2
import face_recognition
import numpy as np
import os
import csv
from datetime import datetime
import threading

# -------------------
# Load Known Faces
# -------------------
images = "images"
known_encodings = []
known_names = []

for filename in os.listdir(images):
    if filename.endswith((".jpg", ".png")):
        img = face_recognition.load_image_file(f"{images}/{filename}")
        encoding = face_recognition.face_encodings(img)[0]
        known_encodings.append(encoding)
        known_names.append(os.path.splitext(filename)[0])

# -------------------
# Attendance Storage
# -------------------
attendance_set = set()

# -------------------
# Face Recognition Thread
# -------------------
cap = None
running = False

def start_recognition():
    global running, cap
    running = True
    cap = cv2.VideoCapture(0)
    
    def recognition_loop():
        while running:
            ret, frame = cap.read()
            if not ret:
                break
            
            rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            face_locations = face_recognition.face_locations(rgb_frame)
            face_encodings = face_recognition.face_encodings(rgb_frame, face_locations)
            
            for encoding in face_encodings:
                matches = face_recognition.compare_faces(known_encodings, encoding)
                name = "Unknown"
                
                if True in matches:
                    first_match_index = matches.index(True)
                    name = known_names[first_match_index]
                    
                    if name not in attendance_set:
                        attendance_set.add(name)
                        now = datetime.now().strftime("%H:%M:%S")
                        tree.insert("", "end", values=(name, now))
                        save_attendance(name, now)
                
            cv2.imshow("Face Recognition", frame)
            if cv2.waitKey(1) & 0xFF == ord('q'):
                stop_recognition()
                break
        
        cap.release()
        cv2.destroyAllWindows()
    
    threading.Thread(target=recognition_loop, daemon=True).start()

def stop_recognition():
    global running
    running = False

def save_attendance(name, time):
    with open("attendance.csv", "a", newline="") as f:
        writer = csv.writer(f)
        writer.writerow([name, time])

# -------------------
# Tkinter GUI
# -------------------
root = tk.Tk()
root.title("Face Recognition Attendance System")
root.geometry("500x400")

start_btn = tk.Button(root, text="Start Recognition", command=start_recognition)
start_btn.pack(pady=5)

stop_btn = tk.Button(root, text="Stop Recognition", command=stop_recognition)
stop_btn.pack(pady=5)

# Table
tree = ttk.Treeview(root, columns=("Name", "Time"), show="headings")
tree.heading("Name", text="Name")
tree.heading("Time", text="Time")
tree.pack(expand=True, fill="both", pady=10)

root.mainloop()

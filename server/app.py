import base64
import json
import os
import smtplib
import threading
import time
import uuid
from email.message import EmailMessage

from flask import Flask, jsonify, request

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 4_000_000

BASE = os.path.expanduser("~/help-inbox")
FILE = os.path.join(BASE, "messages.jsonl")
IMG = os.path.join(BASE, "img")
KEEP_SECONDS = 7 * 24 * 60 * 60
os.makedirs(IMG, exist_ok=True)
LAST = {}
LOCK = threading.Lock()


def cleanup(now):
    for name in os.listdir(IMG):
        path = os.path.join(IMG, name)
        if now - os.path.getmtime(path) > KEEP_SECONDS:
            os.remove(path)
    if not os.path.exists(FILE):
        return
    with open(FILE) as f:
        lines = f.readlines()
    kept = [line for line in lines if now - json.loads(line)["t"] <= KEEP_SECONDS]
    if len(kept) != len(lines):
        with open(FILE, "w") as f:
            f.writelines(kept)


def cleanup_forever():
    while True:
        try:
            with LOCK:
                cleanup(time.time())
        except Exception as e:
            print("cleanup failed", e, flush=True)
        time.sleep(3600)


def mail(rec, img):
    try:
        user = os.environ["MAIL_USER"]
        msg = EmailMessage()
        msg["Subject"] = "Buyzz Help: " + (" ".join(rec["subject"].split()) or "no subject")
        msg["From"] = user
        msg["To"] = os.environ["MAIL_TO"]
        if rec["email"]:
            msg["Reply-To"] = " ".join(rec["email"].split())
        msg.set_content(
            rec["message"] + "\n\n---\napp: " + rec["app"] + "\nname: " + rec["name"] + "\nemail: " + rec["email"]
        )
        if img:
            msg.add_attachment(img, maintype="image", subtype="jpeg", filename="screenshot.jpg")
        with smtplib.SMTP_SSL("smtp.gmail.com", 465, timeout=20) as s:
            s.login(user, os.environ["MAIL_PASS"])
            s.send_message(msg)
    except Exception as e:
        print("mail failed", e, flush=True)


@app.post("/help")
def help_msg():
    data = request.get_json(silent=True)
    if not isinstance(data, dict):
        return jsonify(ok=False), 400
    text = str(data.get("message", "")).strip()
    if len(text) < 5 or len(text) > 4000:
        return jsonify(ok=False), 400
    ip = request.remote_addr
    now = time.time()
    if now - LAST.get(ip, 0) < 20:
        return jsonify(ok=False), 429
    LAST[ip] = now
    img = None
    name = ""
    shot = data.get("screenshot")
    if shot:
        try:
            img = base64.b64decode(shot)
            if len(img) > 3_000_000 or img[:2] != b"\xff\xd8":
                img = None
        except Exception:
            img = None
    if img:
        name = uuid.uuid4().hex + ".jpg"
        with open(os.path.join(IMG, name), "wb") as f:
            f.write(img)
    rec = {
        "t": int(now),
        "name": str(data.get("name", ""))[:100],
        "email": str(data.get("email", ""))[:200],
        "subject": str(data.get("subject", ""))[:200],
        "message": text,
        "app": str(data.get("app", ""))[:50],
        "img": name,
    }
    with LOCK:
        with open(FILE, "a") as f:
            f.write(json.dumps(rec) + "\n")
    threading.Thread(target=mail, args=(rec, img)).start()
    return jsonify(ok=True)


threading.Thread(target=cleanup_forever, daemon=True).start()

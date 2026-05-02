# 🔐 Nyxel Image Security (Android)

A privacy-first Android app for encrypting and protecting images directly on-device.

---

## 🚀 Overview

Nyxel Image Security allows users to securely encrypt, store, view using modern cryptography.
All operations happen locally — no external servers, no plaintext exposure.

---

## 🔑 Core Features

* 🔒 **AES-256-GCM Encryption** (confidentiality + integrity)
* 📁 **On-device secure storage**
* 🔑 **Dual-password system** (optional extra security layer)
* 👁️ **Secure in-app preview**
* 🔄 **Image encryption & decryption with key verification**
* 📤 **Secure sharing (encrypted files)**

---

## ⚙️ Tech Stack

* **Platform:** Android (Native)
* **Language:** Kotlin
* **Encryption:** AES-256-GCM
* **Build:** Gradle (KTS)

---

## 🔄 App Flow

```
Start → Authenticate → Pick Image → Enter Key(s)
→ Encrypt → Store → View / Share / Decrypt
```

---

## 🔒 Security Design

* No plaintext image storage
* GCM authentication prevents tampering
* User-controlled encryption keys
* Optional dual-key system for higher entropy
* Fully on-device processing

---

## 🧪 Future Improvements

* Key derivation (PBKDF2 / Argon2)
* Secure key storage via Android Keystore
* Encrypted backups
* Screenshot protection
* Auto-delete decrypted temporary files

---

## 👨‍💻 Author

Dhruvik (Nyxel)
https://github.com/Dhruvik8849

---
📥 Download

Download this app from Nyxel App Store:
https://nyxel-app-store.vercel.app/

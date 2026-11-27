# JARVIS V4
Advanced Android home launcher starter for Android 10 / armeabi-v7a.

## Build
GitHub Actions workflow can build the debug APK. The app is a HOME launcher and also appears in the app list.

## Local AI
Start the existing Termux llama.cpp server:
```sh
~/llama.cpp/build/bin/llama-server -m ~/models/qwen2.5-0.5b-instruct-q4_k_m.gguf --host 127.0.0.1 --port 8082 -c 512 -t 2 --no-webui
```
The app calls `http://127.0.0.1:8082/v1/chat/completions`.

## Voice
Uses Android SpeechRecognizer (Hindi input) and Android TextToSpeech (India English voice if installed). Exact deep male timbre depends on installed TTS engine/voice. Online AI is not configured yet; do not enter API keys into source code.

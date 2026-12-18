# NanoBrief — Gemini Nano on-device GenAI sample

An original Compose demo of English article summarization using ML Kit's GenAI Summarization API, powered by Gemini Nano through Android AICore. There is no cloud fallback or API key.

**Status: first implementation, not built or tested on a compatible device.**

## Device support

As checked on 18 December 2026, the official [ML Kit GenAI device list](https://developers.google.com/ml-kit/genai/#text_and_image_task_device_support) includes supported Pixel 9, 10 and 11 family models, and selected Samsung Galaxy S25/S26, OnePlus, Motorola and other devices. The published list is extensive and may change. Hardware, firmware, AICore, system model and language availability matter. The app uses the documented runtime availability check rather than assuming a device is supported. Unlocked bootloaders are unsupported.

## Implementation

- `NanoSummarizer`: configures English article summarization, checks feature availability, requests inference and closes the client.
- `NanoViewModel`: models loading, result, errors and readiness; preserves coroutine cancellation.
- `MainActivity`: Compose input, model status, and result UI.
- Model download may need connectivity; the selected inference happens on device.

## Run

Install JDK 17, Android SDK 35, Gradle 8.9 and use an officially supported device. Configure the local Gradle installation in Android Studio (wrapper is not yet generated).

```sh
gradle :app:assembleDebug
```

Paste a non-sensitive English article (401–4000 characters in this sample; the service has its own token limit). Check model status; run summarization only when downloadable, downloading or ready. Initial setup may take time.

## Verification checklist

- [ ] Compile against the documented beta SDK version.
- [ ] Verify unavailable status on unsupported hardware.
- [ ] Verify first-run model setup, available-model inference and errors.
- [ ] Verify airplane-mode inference after setup.
- [ ] Add real device screenshots and tests.

## Official API references

- [Android Developers: Gemini Nano](https://developer.android.com/ai/gemini-nano)
- [ML Kit: Summarization](https://developers.google.com/ml-kit/genai/summarization/android)
- [ML Kit: device compatibility](https://developers.google.com/ml-kit/genai/)

MIT licensed. Not a production app; generated summaries require human review.

# OpenRouterDemo

A demonstration of using [Spring AI](https://docs.spring.io/spring-ai/reference/) 2.0 to access
models from many providers through [OpenRouter](https://openrouter.ai/), which exposes an
OpenAI-compatible API. One configuration, hundreds of models.

## What it shows

- **Spring AI's OpenAI starter pointed at OpenRouter** — since OpenRouter speaks the OpenAI wire
  protocol, the standard `spring-ai-starter-model-openai` works unchanged with a different
  `base-url` (see `src/main/resources/application.yml`).
- **The fluent `ChatClient` API** for simple calls, and `OpenAiChatOptions` for per-request
  model selection.
- **Listing the live model catalog** with the official
  [openai-java](https://github.com/openai/openai-java) SDK (`OpenRouterModels.chatModels()`),
  including filtering for OpenRouter's `~author/family-latest` alias models.
- **Calling several models concurrently** on virtual threads, with a guard assertion that
  validates every hardcoded model slug against the live catalog before spending tokens —
  model slugs change frequently, and a typo otherwise surfaces as a cryptic 400 mid-flight.

## Requirements

- Java 26 (configured via Gradle toolchain; Gradle will download it if needed)
- An OpenRouter API key in the `OPENROUTER_API_KEY` environment variable

## Running

The interesting code is in the tests, which make **live API calls** (the chat tests spend
real tokens; the model-listing tests are free):

```shell
./gradlew test
```

Or run individual tests from your IDE:

| Test | What it does |
|---|---|
| `listAllModels` | Prints every model ID OpenRouter currently offers |
| `listLatestModels` | Prints the `~author/family-latest` alias models |
| `testChatModel` | One call through the auto-configured `ChatClient` |
| `testChatModelWithOptions` | Overrides the model per-request |
| `testSeveralModels` | Fans out one prompt to eight models on virtual threads |

## A note on `-latest` aliases

OpenRouter documents a `~author/family-latest` pattern that resolves to the newest model in a
family. It is not a general-purpose pattern: only a small, curated set of aliases exists
(check `listLatestModels` for the current list). Constructing one for an arbitrary
author/family returns `400: not a valid model ID`.

## Dependencies of note

Spring AI 2.0 brings in `openai-java-core` transitively, but not the client implementation.
This project adds `com.openai:openai-java-client-okhttp` explicitly so the SDK's
`OpenAIClient` can be constructed for catalog queries.

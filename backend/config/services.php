<?php
return [
    "ai" => [
        "url" => env("AI_URL", "http://127.0.0.1:8001"),
        "key" => env("AI_SERVICE_KEY"),
    ],
    "anthropic" => [
        "key" => env("ANTHROPIC_API_KEY"),
        "url" => env("ANTHROPIC_URL", "https://api.anthropic.com"),
        "model" => env("INTERVIEW_MODEL", "claude-haiku-5-5"),
    ],
    "google" => ["client_id" => env("GOOGLE_CLIENT_ID")],
];

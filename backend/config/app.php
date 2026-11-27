<?php
return [
    "name" => "Recruitment",
    "env" => env("APP_ENV", "production"),
    "debug" => (bool) env("APP_DEBUG", false),
    "key" => env("APP_KEY"),
    "cipher" => "AES-256-CBC",
    "url" => env("APP_URL", "http://localhost:8000"),
    "timezone" => "UTC",
    // Times people type or read on the portal (e.g. interview schedules) are Vietnam time;
    // storage and the API stay in UTC.
    "display_timezone" => env("APP_DISPLAY_TIMEZONE", "Asia/Ho_Chi_Minh"),
    "locale" => "vi",
    "fallback_locale" => "en",
];

<?php
return [
    "driver" => "file",
    "lifetime" => 120,
    "files" => storage_path("framework/sessions"),
    "cookie" => "recruitment_session",
    "path" => "/",
    "secure" => env("SESSION_SECURE_COOKIE", false),
    "http_only" => true,
    "same_site" => "lax",
];

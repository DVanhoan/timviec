<?php
return [
    "default" => "single",
    "channels" => [
        "single" => [
            "driver" => "single",
            "path" => storage_path("logs/laravel.log"),
            "level" => "warning",
        ],
        // Local mailer writes messages at debug level; keep them out of laravel.log.
        "mail" => [
            "driver" => "single",
            "path" => storage_path("logs/mail.log"),
            "level" => "debug",
        ],
        "stderr" => [
            "driver" => "monolog",
            "handler" => Monolog\Handler\StreamHandler::class,
            "with" => ["stream" => "php://stderr"],
        ],
    ],
];

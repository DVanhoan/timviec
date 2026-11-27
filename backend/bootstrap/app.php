<?php
use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use Illuminate\Http\Request;
return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__ . "/../routes/web.php",
        api: __DIR__ . "/../routes/api.php",
        commands: __DIR__ . "/../routes/console.php",
        health: "/up",
    )
    ->withMiddleware(function (Middleware $m) {
        $m->alias([
            "role" => App\Http\Middleware\Role::class,
            "active" => App\Http\Middleware\ActiveUser::class,
        ]);
        $m->redirectGuestsTo("/login");
        $m->redirectUsersTo(fn(Request $r) => App\Http\Controllers\Web\AuthController::home($r->user()));
    })
    ->withExceptions(function (Exceptions $e) {
        $e->render(
            fn(
                \Illuminate\Http\Client\ConnectionException $x,
                Request $r,
            ) => response()->json(["message" => "Dịch vụ AI chưa sẵn sàng"], 503),
        );
        $e->shouldRenderJsonWhen(
            fn(Request $r, Throwable $x) => $r->is("api/*") || $r->expectsJson(),
        );
    })
    ->create();

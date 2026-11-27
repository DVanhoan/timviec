<?php
namespace App\Services;
use Illuminate\Support\Facades\Http;
use Illuminate\Http\Client\ConnectionException;
class AiClient
{
    private function endpoint(string $path)
    {
        return rtrim(config("services.ai.url"), "/") . $path;
    }
    private function client()
    {
        return Http::timeout(35)
            ->withHeaders(["X-Service-Key" => config("services.ai.key")])
            ->acceptJson();
    }
    public function parse(string $path, string $name): array
    {
        $response = $this->client()
            ->attach("file", fopen($path, "rb"), $name)
            ->post($this->endpoint("/v1/parse"));
        if (!$response->successful()) {
            throw new \RuntimeException(
                "AI parsing failed: " . $response->status(),
            );
        }
        return $response->json();
    }
    public function match(array $candidate, array $job): array
    {
        try {
            $response = $this->client()->post($this->endpoint("/v1/match"), [
                "candidate" => $candidate,
                "job" => $job,
            ]);
        } catch (ConnectionException $e) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng, vui lòng thử lại.",
                $e,
            );
        }
        if (!$response->successful()) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng, vui lòng thử lại.",
            );
        }
        return $response->json();
    }
    public function batch(array $candidate, array $jobs): array
    {
        try {
            $response = $this->client()->post(
                $this->endpoint("/v1/match-batch"),
                ["candidate" => $candidate, "jobs" => $jobs],
            );
        } catch (ConnectionException $e) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng.",
                $e,
            );
        }
        if (!$response->successful()) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng.",
            );
        }
        return $response->json();
    }
    /** One job against up to 50 candidate profiles (talent search). */
    public function candidates(array $job, array $candidates): array
    {
        try {
            $response = $this->client()->post($this->endpoint("/v1/match-candidates"), [
                "job" => $job,
                "candidates" => $candidates,
            ]);
        } catch (ConnectionException $e) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(503, "Dịch vụ AI chưa sẵn sàng.", $e);
        }
        if (!$response->successful()) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(503, "Dịch vụ AI chưa sẵn sàng.");
        }
        return $response->json();
    }
    /** Turn-based interviewer (ai/service/interview.py). */
    public function interview(string $action, array $body): array
    {
        try {
            $response = $this->client()->post($this->endpoint("/v1/interview/$action"), $body);
        } catch (ConnectionException $e) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng, vui lòng thử lại.",
                $e,
            );
        }
        if (!$response->successful()) {
            throw new \Symfony\Component\HttpKernel\Exception\HttpException(
                503,
                "Dịch vụ AI chưa sẵn sàng, vui lòng thử lại.",
            );
        }
        return $response->json();
    }
}

<?php
namespace App\Policies;
use App\Models\{Application, User};
class ApplicationPolicy
{
    public function view(User $user, Application $application): bool
    {
        return $application->user_id === $user->id ||
            $this->review($user, $application);
    }
    public function review(User $user, Application $application): bool
    {
        return $user->role === "employer" &&
            $application->job?->company?->user_id === $user->id;
    }
}

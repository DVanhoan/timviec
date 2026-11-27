<?php
namespace App\Policies;
use App\Models\{JobPost, User};
class JobPostPolicy
{
    /** Edit, close/reopen and view applicants: only the owning employer. */
    public function manage(User $user, JobPost $job): bool
    {
        return $user->role === "employer" &&
            $job->company?->user_id === $user->id;
    }
}

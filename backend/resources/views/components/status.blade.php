@props(['status'])
@php($color = ['submitted' => '', 'reviewing' => 'orange', 'shortlisted' => 'green', 'interview' => 'orange', 'hired' => 'green', 'rejected' => 'red'][$status] ?? 'gray')
<span class="badge {{ $color }}">{{ \App\Services\ApplicationService::label($status) }}</span>

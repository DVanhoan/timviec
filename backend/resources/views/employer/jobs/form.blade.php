@extends('layouts.app')
@section('title', $job->exists ? 'Sửa tin' : 'Đăng tin mới')
@section('content')
<div class="page-head">
    <div><h1>{{ $job->exists ? 'Sửa tin: ' . $job->title : 'Đăng tin mới' }}</h1><p>Kỹ năng được AI dùng để chấm điểm phù hợp với CV ứng viên</p></div>
</div>
<form class="card" method="post" action="{{ $job->exists ? route('employer.jobs.update', $job) : route('employer.jobs.store') }}">
    @csrf
    @if ($job->exists) @method('put') @endif
    <div class="grid grid-2">
        <x-field name="title" label="Vị trí tuyển dụng" :value="$job->title" required />
        <x-field name="location" label="Địa điểm" :value="$job->location" required />
        <x-field name="category" label="Ngành" :value="$job->category ?? 'Technology'" required />
        <x-field name="level" label="Cấp bậc" :value="$job->level ?? 'Junior'" required />
        <x-field name="employment_type" label="Loại hình" type="select" :options="\App\Http\Requests\JobRequest::EMPLOYMENT_TYPES" :value="$job->employment_type ?? 'full_time'" required />
        <x-field name="workplace" label="Hình thức làm việc" type="select" :options="\App\Http\Requests\JobRequest::WORKPLACES" :value="$job->workplace ?? 'on_site'" required />
    </div>
    <x-field name="skills" label="Kỹ năng yêu cầu" :value="implode(', ', $job->skills ?? [])" required hint="Phân tách bằng dấu phẩy, ví dụ: Kotlin, Android, Git" />
    <div class="grid grid-4">
        <x-field name="experience_years" label="Số năm kinh nghiệm" type="number" :value="$job->experience_years ?? 0" min="0" max="60" step="0.5" required />
        <x-field name="salary_min" label="Lương tối thiểu" type="number" :value="$job->salary_min" min="0" />
        <x-field name="salary_max" label="Lương tối đa" type="number" :value="$job->salary_max" min="0" />
        <x-field name="currency" label="Tiền tệ" type="select" :options="['VND' => 'VND', 'USD' => 'USD']" :value="$job->currency ?? 'VND'" required />
    </div>
    <div class="grid grid-4">
        <x-field name="deadline" label="Hạn nộp hồ sơ" type="date" :value="$job->deadline?->format('Y-m-d')" :min="\App\Models\JobPost::today()" hint="Bỏ trống nếu tuyển liên tục. Quá hạn tin tự đóng." />
    </div>
    <x-field name="description" label="Mô tả công việc" type="textarea" :value="$job->description" required />
    <x-field name="requirements" label="Yêu cầu" type="textarea" :value="$job->requirements" />
    <x-field name="benefits" label="Quyền lợi" type="textarea" :value="$job->benefits" />
    <label class="check"><input type="hidden" name="is_active" value="0"><input type="checkbox" name="is_active" value="1" @checked(old('is_active', $job->is_active ?? true))> Hiển thị tin (đang mở)</label>
    <p></p>
    <div class="row">
        <button class="btn" type="submit">{{ $job->exists ? 'Lưu thay đổi' : 'Đăng tin' }}</button>
        <a class="btn ghost" href="{{ route('employer.jobs.index') }}">Huỷ</a>
    </div>
</form>
@endsection

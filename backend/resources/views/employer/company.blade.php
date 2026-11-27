@extends('layouts.app')
@section('title', 'Hồ sơ công ty')
@section('content')
<div class="page-head"><div><h1>Hồ sơ công ty</h1><p>Thông tin hiển thị cho ứng viên trên ứng dụng</p></div></div>
<div class="grid grid-3">
    <form class="card span-2" method="post" action="{{ route('employer.company.update') }}">
        @csrf @method('put')
        <x-field name="name" label="Tên công ty" :value="$company->name" required />
        <x-field name="description" label="Giới thiệu" type="textarea" :value="$company->description" />
        <div class="grid grid-2">
            <x-field name="website" label="Website" type="url" :value="$company->website" placeholder="https://" />
            <x-field name="location" label="Địa điểm" :value="$company->location" />
            <x-field name="industry" label="Lĩnh vực" :value="$company->industry" />
            <x-field name="employee_size" label="Quy mô" :value="$company->employee_size" placeholder="50–100 nhân viên" />
            <x-field name="company_type" label="Loại hình công ty" :value="$company->company_type" />
            <x-field name="founded_year" label="Năm thành lập" type="number" :value="$company->founded_year" min="1800" max="2100" />
        </div>
        <x-field name="specialization" label="Chuyên môn" :value="$company->specialization" />
        <button class="btn" type="submit">Lưu thay đổi</button>
    </form>
    <div class="card">
        <h2>Ảnh công ty</h2>
        <p class="muted">Tối đa {{ \App\Http\Controllers\Web\Employer\CompanyController::MAX_PHOTOS }} ảnh, mỗi ảnh ≤ 3 MB.</p>
        @if ($photos->isNotEmpty())
            <div class="photos" style="margin-bottom:14px">
                @foreach ($photos as $photo)
                    <figure>
                        <img src="{{ route('files.company-photo', $photo->id) }}" alt="Ảnh công ty">
                        <form method="post" action="{{ route('employer.company.photos.destroy', $photo->id) }}" onsubmit="return confirm('Xoá ảnh này?')">
                            @csrf @method('delete')<button class="btn danger sm" type="submit">Xoá</button>
                        </form>
                    </figure>
                @endforeach
            </div>
        @endif
        @if ($photos->count() < \App\Http\Controllers\Web\Employer\CompanyController::MAX_PHOTOS)
            <form method="post" action="{{ route('employer.company.photos.store') }}" enctype="multipart/form-data">
                @csrf
                <div class="field"><input type="file" name="file" accept="image/jpeg,image/png,image/webp" required></div>
                <button class="btn secondary" type="submit">Tải ảnh lên</button>
            </form>
        @endif
    </div>
</div>
@endsection

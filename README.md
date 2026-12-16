Set-Location "D:\DuAnThucTap"
$utf8 = [System.Text.UTF8Encoding]::new($false)

$readme = @'
# Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng

> Nền tảng đặt và giao thức ăn nhanh trực tuyến kết nối **Khách hàng**, **Nhà hàng đối tác**, **Tài xế giao hàng** và **Quản trị viên hệ thống** trên một cấu trúc dữ liệu 21 bảng thống nhất, phân quyền chặt chẽ và sẵn sàng triển khai trên Render và Vercel.

![Status](https://img.shields.io/badge/status-Base%20Ready-brightgreen)
![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18.1-4169E1?logo=postgresql)
![JWT](https://img.shields.io/badge/Auth-JWT%20Stateless-orange)
![Deploy](https://img.shields.io/badge/Deploy-Render%20%2B%20Vercel-black)

## Mục lục

- [1. Giới thiệu](#1-giới-thiệu)
- [2. Tính năng chính](#2-tính-năng-chính)
- [3. Phạm vi MVP](#3-phạm-vi-mvp)
- [4. Kiến trúc](#4-kiến-trúc)
- [5. Tech stack](#5-tech-stack)
- [6. Cấu trúc repository](#6-cấu-trúc-repository)
- [7. Bắt đầu nhanh](#7-bắt-đầu-nhanh)
- [8. Quy ước phát triển](#8-quy-ước-phát-triển)
- [9. Kiểm thử](#9-kiểm-thử)
- [10. Bảo mật và quyền riêng tư](#10-bảo-mật-và-quyền-riêng-tư)
- [11. Lộ trình](#11-lộ-trình)
- [12. Rủi ro và câu hỏi còn mở](#12-rủi-ro-và-câu-hỏi-còn-mở)
- [13. Tài liệu](#13-tài-liệu)
- [14. Đóng góp](#14-đóng-góp)
- [15. Đội ngũ](#15-đội-ngũ)
- [16. Giấy phép](#16-giấy-phép)

---

## 1. Giới thiệu

**Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng** số hóa toàn bộ quy trình từ khâu tìm kiếm món ăn, đặt đơn, nhà hàng tiếp nhận chế biến, điều phối tài xế giao nhận cho tới thanh toán, đánh giá và đối soát vận hành.

Hành trình xử lý một đơn hàng trên hệ thống:

```text
Khách đặt món (CUSTOMER) → Nhà hàng xác nhận & chuẩn bị (RESTAURANT) → Tài xế nhận & giao (DRIVER) → Hoàn tất & Đánh giá
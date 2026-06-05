/* ================================================================
   app.js — Savora · User-facing pages JS
   ================================================================ */

'use strict';

/* ── Format tiền VNĐ ─────────────────────────────────────────── */
function formatVND(amount) {
    return new Intl.NumberFormat('vi-VN').format(amount) + '₫';
}

/* ── Toast notification ──────────────────────────────────────── */
function showToast(message, type = 'success') {
    const colors = {
        success: { bg: '#f0fdf4', border: '#15803d', color: '#15803d' },
        error:   { bg: '#fef2f2', border: '#dc2626', color: '#dc2626' },
        info:    { bg: '#eff6ff', border: '#1d4ed8', color: '#1d4ed8' },
        warning: { bg: '#fff7ed', border: '#c2410c', color: '#c2410c' },
    };
    const c = colors[type] || colors.success;
    const box = document.createElement('div');
    box.style.cssText = `position:fixed;top:20px;right:20px;z-index:99999;min-width:260px;max-width:340px;
        background:${c.bg};border-left:4px solid ${c.border};color:${c.color};
        display:flex;align-items:center;gap:10px;border-radius:10px;
        padding:14px 16px;box-shadow:0 4px 20px rgba(0,0,0,0.12);
        font-size:14px;font-weight:500;animation:slideIn .3s ease;`;
    box.textContent = message;
    document.body.appendChild(box);
    setTimeout(() => { box.style.opacity = '0'; box.style.transition = 'opacity .3s'; }, 2700);
    setTimeout(() => box.remove(), 3000);
}

/* ── Confirm dialog ──────────────────────────────────────────── */
function confirmAction(message, callback) {
    if (window.confirm(message)) callback();
}

/* ── Scroll to top button ────────────────────────────────────── */
window.addEventListener('scroll', function () {
    const btn = document.getElementById('scrollTopBtn');
    if (!btn) return;
    btn.style.display = window.scrollY > 300 ? 'flex' : 'none';
});

/* ── Active nav link highlight ───────────────────────────────── */
document.addEventListener('DOMContentLoaded', function () {
    const path = window.location.pathname;
    document.querySelectorAll('a[href]').forEach(function (a) {
        if (a.getAttribute('href') === path) a.classList.add('active');
    });
});

const style = document.createElement('style');
style.textContent = `@keyframes slideIn { from { opacity:0; transform:translateX(20px); } to { opacity:1; transform:translateX(0); } }`;
document.head.appendChild(style);

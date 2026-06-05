/* ================================================================
   admin.js — Savora Admin Panel · Shared utilities
   ================================================================ */

'use strict';

/* ── Format tiền VNĐ ─────────────────────────────────────────── */
function fmtMoney(v) {
    return new Intl.NumberFormat('vi-VN').format(v) + ' ₫';
}

/* ── Toast notification ──────────────────────────────────────── */
function showToast(msg, type) {
    type = type || 'success';
    var colors = {
        success: { bg:'#f0fdf4', border:'#15803d', color:'#15803d', icon:'✅' },
        error:   { bg:'#fef2f2', border:'#dc2626', color:'#dc2626', icon:'❌' },
        warning: { bg:'#fff7ed', border:'#c2410c', color:'#c2410c', icon:'⚠️' },
        info:    { bg:'#eff6ff', border:'#1d4ed8', color:'#1d4ed8', icon:'ℹ️' },
    };
    var c = colors[type] || colors.success;
    var box = document.createElement('div');
    box.style.cssText = 'position:fixed;top:20px;right:20px;z-index:99999;min-width:280px;max-width:360px;' +
        'background:' + c.bg + ';border-left:4px solid ' + c.border + ';color:' + c.color + ';' +
        'display:flex;align-items:flex-start;gap:12px;border-radius:10px;' +
        'padding:14px 16px;box-shadow:0 4px 24px rgba(0,0,0,0.13);font-size:14px;font-weight:500;' +
        'animation:toastIn .3s ease;font-family:"DM Sans",sans-serif;';
    box.innerHTML = '<span>' + c.icon + '</span><span>' + msg + '</span>';
    document.body.appendChild(box);
    setTimeout(function () { box.style.opacity = '0'; box.style.transition = 'opacity .3s'; }, 2700);
    setTimeout(function () { box.remove(); }, 3000);
}

/* ── Escape HTML ─────────────────────────────────────────────── */
function esc(s) {
    if (!s) return '';
    return String(s)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

/* ── Confirm dialog ──────────────────────────────────────────── */
function confirmAdmin(msg, callback) {
    if (window.confirm(msg)) callback();
}

/* ── Table filter (search input) ─────────────────────────────── */
function initTableSearch(inputId, tableId) {
    var input = document.getElementById(inputId);
    var table = document.getElementById(tableId);
    if (!input || !table) return;
    input.addEventListener('input', function () {
        var q = this.value.toLowerCase();
        table.querySelectorAll('tbody tr').forEach(function (row) {
            row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
        });
    });
}

/* ── Date range filter ───────────────────────────────────────── */
function applyDateRange(fromId, toId, callback) {
    var from = document.getElementById(fromId);
    var to   = document.getElementById(toId);
    if (!from || !to) return;
    var fromVal = from.value ? new Date(from.value) : null;
    var toVal   = to.value   ? new Date(to.value)   : null;
    if (toVal) toVal.setHours(23, 59, 59);
    if (callback) callback(fromVal, toVal);
}

function resetDateRange(fromId, toId, callback) {
    var from = document.getElementById(fromId);
    var to   = document.getElementById(toId);
    if (from) from.value = '';
    if (to)   to.value   = '';
    if (callback) callback(null, null);
}

/* ── Active sidebar nav ──────────────────────────────────────── */
document.addEventListener('DOMContentLoaded', function () {
    var path = window.location.href;
    document.querySelectorAll('.nav-item').forEach(function (a) {
        if (path.includes(a.getAttribute('href'))) a.classList.add('active');
    });
});

/* ── Keyframe animation ──────────────────────────────────────── */
(function () {
    var s = document.createElement('style');
    s.textContent = '@keyframes toastIn { from { opacity:0; transform:translateX(30px); } to { opacity:1; transform:translateX(0); } }';
    document.head.appendChild(s);
})();

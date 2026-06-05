// ── Hàm khởi tạo hero slideshow ──────────────────────────────
function initSlideshow(top) {
    var slides    = document.getElementById('heroSlides');
    var dotsWrap  = document.getElementById('heroDots');
    var labelWrap = document.getElementById('heroSlideLabel');
    var labelName = document.getElementById('heroLabelName');
    var labelStars= document.getElementById('heroLabelStars');
    var labelRank = document.getElementById('heroLabelRank');
    if (!slides || !top || top.length === 0) return;

    // Xoá slide/dot cũ nếu có
    slides.innerHTML = '';
    dotsWrap.innerHTML = '';

    var rankLabels = ['🥇','🥈','🥉'];
    var current = 0, timer = null;

    top.slice(0, 8).forEach(function(item, idx) {
        // Slide
        var slide = document.createElement('div');
        slide.className = 'hero-slide' + (idx === 0 ? ' active' : '');
        slide.style.backgroundImage = 'url(' + item.hinhAnh + ')';
        slide.dataset.name = item.tenMon;
        slide.dataset.avg  = parseFloat(item.avg).toFixed(1);
        slide.dataset.rank = idx;
        slides.appendChild(slide);

        // Dot
        var dot = document.createElement('div');
        dot.className = 'hero-dot' + (idx === 0 ? ' active' : '');
        dot.dataset.idx = idx;
        dot.addEventListener('click', function() { goSlide(parseInt(this.dataset.idx)); });
        dotsWrap.appendChild(dot);
    });

    var allSlides = slides.querySelectorAll('.hero-slide');
    var allDots   = dotsWrap.querySelectorAll('.hero-dot');

    function updateLabel(idx) {
        if (!allSlides[idx]) return;
        var s = allSlides[idx];
        var avgVal = parseFloat(s.dataset.avg);
        var filled = Math.round(avgVal);
        labelName.textContent  = s.dataset.name;
        labelStars.textContent = '★'.repeat(filled) + '☆'.repeat(5 - filled) + ' ' + s.dataset.avg;
        var r = parseInt(s.dataset.rank);
        labelRank.textContent = r < 3 ? rankLabels[r] : ('#' + (r + 1));
        labelRank.style.background = r === 0 ? '#ca8a04' : r === 1 ? '#6b7280' : r === 2 ? '#9a3412' : 'var(--orange)';
        labelWrap.classList.remove('visible');
        setTimeout(function(){ labelWrap.classList.add('visible'); }, 60);
    }

    function goSlide(idx) {
        allSlides[current].classList.remove('active');
        allDots[current].classList.remove('active');
        current = (idx + allSlides.length) % allSlides.length;
        allSlides[current].classList.add('active');
        allDots[current].classList.add('active');
        updateLabel(current);
        if (timer) clearInterval(timer);
        timer = setInterval(function(){ goSlide(current + 1); }, 5000);
    }

    updateLabel(0);
    timer = setInterval(function(){ goSlide(current + 1); }, 5000);
}

// ── Slideshow: gọi topAll → hiển thị tất cả phong cách trên banner ──
(function loadTopRated() {
    var ctx = '';
    fetch(ctx + '/rating?action=topAll')
        .then(function(r){ return r.json(); })
        .then(function(top) {
            if (!Array.isArray(top) || top.length === 0) return;
            // hinhAnh từ API là "/images/..." → cần prepend contextPath (tránh double-prepend)
            top.forEach(function(item) {
                if (item.hinhAnh && !item.hinhAnh.startsWith('http') && !item.hinhAnh.startsWith(ctx)) {
                    item.hinhAnh = ctx + item.hinhAnh;
                }
            });
            initSlideshow(top);
        })
        .catch(function(err){ console.error('[Slideshow] topAll error:', err); });
})();

// ── Load rating cho tất cả card khi trang load ───────────────
function loadAllRatings() {
    document.querySelectorAll("[id^='rating-']").forEach(function(el) {
        var monAnId = el.id.replace("rating-", "");
        fetch("/rating?monAnId=" + monAnId)
        .then(function(r){ return r.json(); })
        .then(function(d){
            var starsEl = el.querySelector(".rating-stars-display");
            var countEl = el.querySelector(".rating-count-display");
            if (d.count === 0) {
                starsEl.textContent = "★★★★★";
                starsEl.classList.remove("has-rating");
                countEl.textContent = "Chưa có đánh giá";
            } else {
                var avg = parseFloat(d.avg);
                var filled = Math.round(avg);
                starsEl.textContent = "★".repeat(filled) + "☆".repeat(5 - filled);
                starsEl.classList.add("has-rating");
                countEl.textContent = avg.toFixed(1) + " (" + d.count + " đánh giá)";
            }
        }).catch(function(){});
    });
}
loadAllRatings();

// ── Mở modal xem đánh giá ────────────────────────────────────
function openRatingModal(monAnId, tenMon) {
    document.getElementById("ratingModalTitle").textContent = "Đánh giá: " + tenMon;
    document.getElementById("ratingModalAvg").innerHTML = "<span>Đang tải...</span>";
    document.getElementById("ratingModalList").innerHTML = "";
    document.getElementById("ratingModal").classList.add("open");

    fetch("/rating?monAnId=" + monAnId)
    .then(function(r){ return r.json(); })
    .then(function(d){
        // Avg block
        if (d.count === 0) {
            document.getElementById("ratingModalAvg").innerHTML =
                '<span style="color:#9ca3af;font-size:14px;">Chưa có đánh giá nào cho món này</span>';
        } else {
            var avg = parseFloat(d.avg);
            var filled = Math.round(avg);
            document.getElementById("ratingModalAvg").innerHTML =
                '<span class="big-star">' + "★".repeat(filled) + '</span>'
              + '<span class="avg-num">' + avg.toFixed(1) + '</span>'
              + '<span class="avg-count">/ 5 &nbsp;(&nbsp;' + d.count + ' đánh giá)</span>';
        }
        // List
        var html = "";
        if (d.list.length === 0) {
            html = '<div class="no-review">😊 Hãy là người đầu tiên đánh giá món này!</div>';
        } else {
            d.list.forEach(function(r){
                var stars = "★".repeat(r.soSao) + "☆".repeat(5 - r.soSao);
                html += '<div class="review-item">'
                      + '  <div class="review-item-head">'
                      + '    <span class="review-item-name">' + escHtml(r.hoTen) + '</span>'
                      + '    <span class="review-item-stars">' + stars + '</span>'
                      + '  </div>'
                      + '  <div class="review-item-time">' + r.thoiGian + '</div>'
                      + (r.noiDung ? '<div class="review-item-text">' + escHtml(r.noiDung) + '</div>' : "")
                      + (r.phanHoi ? '<div class="review-item-reply">💬 <strong>Phản hồi:</strong> ' + escHtml(r.phanHoi) + '</div>' : "")
                      + '</div>';
            });
        }
        document.getElementById("ratingModalList").innerHTML = html;
    }).catch(function(){
        document.getElementById("ratingModalList").innerHTML = '<div class="no-review">Không thể tải đánh giá</div>';
    });
}

function closeRatingModal() {
    document.getElementById("ratingModal").classList.remove("open");
}
document.getElementById("ratingModal").addEventListener("click", function(e){
    if (e.target === this) closeRatingModal();
});
(function() {
    var WS_URL   = 'ws://' + location.host + '/ws/chat';
    var API      = '/chat';
    var MY_EMAIL = '';
    var chatWs   = null;
    var isOpen   = false;
    var historyLoaded = false;
	var lastMsgCount  = 0;

    // Lịch sử hội thoại (chỉ dùng để track nội dung)
    var chatHistory = [];

    // ── WebSocket ────────────────────────────────────────────────────
    function connectWS() {
        chatWs = new WebSocket(WS_URL);
        chatWs.onopen = function() {};
        chatWs.onmessage = function(e) {
            try { onMsg(JSON.parse(e.data)); } catch(ex) {}
        };
        chatWs.onclose = function() { setTimeout(connectWS, 3000); };
        chatWs.onerror = function() {};
    }

	function onMsg(msg) {
		console.log('[onMsg]', msg.type, msg); 
	    if (msg.type === 'ADMIN' ) {
			console.log('[onMsg] isOpen=', isOpen); 
	        removeTyping();
	        if (isOpen) {
	            historyLoaded = false;
	            lastMsgCount = 0;
	            loadHistory();
	            markReadForCustomer();
	        } else {
	            bumpBadge();
	            historyLoaded = false;
	            lastMsgCount = 0;
	        }
	    }
	    if (msg.type === 'CUSTOMER' && msg.from === MY_EMAIL) {
	        // optimistic append đã làm rồi
	    }
	}

    // ── Toggle panel ─────────────────────────────────────────────────
    window.chatToggle = function() {
        isOpen = !isOpen;
        var box = document.getElementById('chatBox');
        box.classList.toggle('open', isOpen);
        box.setAttribute('aria-hidden', String(!isOpen));
        if (isOpen) {
            clearBadge();
            markReadForCustomer();
			if (!historyLoaded) {    // ← thêm điều kiện
			        loadHistory();
			        historyLoaded = true;
			    }
            setTimeout(function() {
                document.getElementById('chatInput').focus();
                scrollBottom();
            }, 250);
        }
    };

    // ── Quick reply ───────────────────────────────────────────────────
  window.chatQuickReply = function(type) {
    hideQuickWrap();
    if (type === 'donhang') {
        appendMsg('📦 Đơn hàng', now(), true);
        // KHÔNG sendToWS ở đây — chỉ hiện danh sách đơn phía khách
        // Admin chỉ nhận tin khi khách bấm vào đơn cụ thể (chatSelectOrder đã có sendToWS)
        loadOrdersAndShow();
    } else if (type === 'tuvan') {
        appendMsg('🍜 Tư vấn món ăn', now(), true);
        // KHÔNG sendToWS ở đây — chỉ hiện danh sách card món phía khách
        // Admin chỉ nhận tin khi khách bấm vào card món cụ thể (card.addEventListener đã có sendToWS)
        loadTopRatedAndShow();
    } else if (type === 'khuyenmai') {
        var msg2 = '🎁 Bạn đang có chương trình khuyến mãi gì không?';
        appendMsg('🎁 Khuyến mãi', now(), true);
        chatHistory.push({ role: 'user', content: msg2 });
        sendToWS(msg2, 'TEXT');   // Khuyến mãi vẫn gửi thẳng vì không có bước chọn thêm
        showAdminTyping();
        sendToAI(msg2);
    }
};

    function hideQuickWrap() {
        var el = document.getElementById('chatQuickWrap');
        if (el) el.style.display = 'none';
    }

    // ── Tải đơn hàng và hiện trong chat ──────────────────────────────
    // ── Context đơn hàng đang hỗ trợ ────────────────────────────────
    var currentOrderContext = null;

    function loadOrdersAndShow() {
        fetch('/orders')
            .then(function(r) { return r.json(); })
            .then(function(data) {
                removeTyping();
                if (!data || !data.length) {
                    appendMsg('Bạn chưa có đơn hàng nào. Hãy đặt món ngay nhé! 🍽️', now(), false);
                    return;
                }
                var area = document.getElementById('chatMessages');
                var row = document.createElement('div');
                row.className = 'chat-row admin';
                row.innerHTML = '<div class="chat-bubble chat-bubble-admin">Đây là các đơn hàng gần đây của bạn — bấm vào đơn cần hỗ trợ nhé 👇</div><div class="chat-time">' + now() + '</div>';
                area.appendChild(row);

                data.slice(0, 5).forEach(function(dh) {
                    var card = document.createElement('div');
                    card.className = 'chat-row admin';
                    var statusLabel = statusText(dh.trangThai);
                    var monSnippet = (dh.chiTietDonHang || []).slice(0,2).map(function(ct){
                        return '<div class="coc-item">🍽 ' + escHtml(ct.tenMon) + ' <span class="coc-qty">x'+ct.soLuong+'</span></div>';
                    }).join('') + ((dh.chiTietDonHang||[]).length > 2 ? '<div class="coc-item" style="color:#b0a99e">+' + ((dh.chiTietDonHang||[]).length-2) + ' món nữa...</div>' : '');
                    var cardEl = document.createElement('div');
                    cardEl.className = 'chat-order-card2';
                    cardEl.innerHTML =
                        '<div class="coc-header">'
                        + '<span class="chat-order-id">#SV-' + dh.donHangId + '</span>'
                        + '<span class="coc-status-badge coc-s' + dh.trangThai + '">' + statusLabel + '</span>'
                        + '</div>'
                        + (monSnippet ? '<div class="coc-items">' + monSnippet + '</div>' : '')
                        + '<div class="coc-footer">'
                        + '<span class="coc-date">' + (dh.ngayCapNhat||'').substring(0,10) + '</span>'
                        + '<span class="coc-price">' + formatVND(dh.tongTien) + '</span>'
                        + '</div>';
                    cardEl.addEventListener('click', (function(dhRef){ return function(){ chatSelectOrder(dhRef); }; })(dh));
                    card.appendChild(cardEl);
                    var timeEl = document.createElement('div');
                    timeEl.className = 'chat-time';
                    timeEl.textContent = now();
                    card.appendChild(timeEl);
                    area.appendChild(card);
                });
                scrollBottom();
            })
            .catch(function() {
                removeTyping();
                appendMsg('Không thể tải đơn hàng lúc này, bạn thử lại sau nhé 🙏', now(), false);
            });
    }

    window.chatSelectOrder = function(dh) {
        if (typeof dh === 'string') { try { dh = JSON.parse(dh); } catch(e) { return; } }
        currentOrderContext = dh;
        var statusLabel = statusText(dh.trangThai);
        // ── Bubble card đơn đẹp (phía khách — hiển thị ngay) ──
        var area = document.getElementById('chatMessages');
        var bubble = document.createElement('div');
        bubble.className = 'chat-row me';
        var itemsHtml = (dh.chiTietDonHang || []).map(function(ct){
            return '<div class="cod-item">🍽 ' + escHtml(ct.tenMon)
                 + ' <span class="cod-qty">x' + ct.soLuong + '</span>'
                 + ' <span class="cod-price">' + formatVND(ct.donGia * ct.soLuong) + '</span></div>';
        }).join('');
        bubble.innerHTML =
            '<div class="chat-bubble chat-bubble-me chat-order-detail-bubble">'
            + '<div class="cod-title">📦 Đơn #SV-' + dh.donHangId + '</div>'
            + '<div class="cod-status">' + statusLabel + '</div>'
            + itemsHtml
            + '<div class="cod-total">💰 Tổng: <strong>' + formatVND(dh.tongTien) + '</strong></div>'
            + '</div>'
            + '<div class="chat-time">' + now() + '</div>';
        area.appendChild(bubble);
        scrollBottom();
        // ── Gửi WS cho admin — loai = ORDER_CARD, text = JSON đơn hàng ──
        var orderPayload = JSON.stringify({
            donHangId:      dh.donHangId,
            trangThai:      dh.trangThai,
            trangThaiLabel: statusLabel,
            tongTien:       dh.tongTien,
            ngayDat:        dh.ngayDat || '',
            diaChi:         dh.diaChi  || '',
            chiTietDonHang: dh.chiTietDonHang || []
        });
        sendToWS(orderPayload, 'ORDER_CARD');
        // Context cho AI
        var wsText = 'Tôi cần hỗ trợ đơn #SV-' + dh.donHangId + ' (' + statusLabel + ')';
        chatHistory.push({ role: 'user', content: wsText });
        // AI auto-reply
        showAdminTyping();
        sendToAI(wsText);
    };

    function statusText(t) {
        var map = { 0: '⏳ Chờ xác nhận', 1: '🍳 Đang chế biến', 2: '🚴 Đang giao', 3: '✔️ Hoàn thành', 4: '❌ Đã hủy' };
        return map[t] || 'Trạng thái ' + t;
    }

    function formatVND(n) {
        return Number(n).toLocaleString('vi-VN') + '₫';
    }

    // ── Gửi tin thường (AI reply luôn) ───────────────────────────────
    window.chatSend = function() {
        var ta   = document.getElementById('chatInput');
        var text = ta.value.trim();
        if (!text) return;
        hideQuickWrap();

        appendMsg(text, now(), true);
        chatHistory.push({ role: 'user', content: text });
        sendToWS(text, 'TEXT');
        showAdminTyping();
        sendToAI(text);

        ta.value = '';
        ta.style.height = '';
    };

    function sendToWS(text, loai) {
        if (chatWs && chatWs.readyState === WebSocket.OPEN) {
            chatWs.send(JSON.stringify({
                type: 'CUSTOMER',
                from: MY_EMAIL,
                text: text,
                loai: loai || 'TEXT'
            }));
        }
    }

    // ── AI Auto-reply ─────────────────────────────────────────────────
    function sendToAI(userText) {
        // Xây system prompt có context đơn hàng nếu có
        var orderCtx = '';
        if (currentOrderContext) {
            var dh = currentOrderContext;
            var statusMap = { 0: 'Chờ xác nhận', 1: 'Đang chế biến', 2: 'Đang giao', 3: 'Hoàn thành', 4: 'Đã hủy' };
            var monList = (dh.chiTietDonHang || []).map(function(ct){
                return ct.tenMon + ' x' + ct.soLuong + ' (' + Number(ct.donGia).toLocaleString('vi-VN') + '₫)';
            }).join(', ');
            orderCtx = ' | Đơn hàng: #SV-' + dh.donHangId
                + ' | Trạng thái: ' + (statusMap[dh.trangThai] || dh.trangThai)
                + ' | Món: ' + (monList || 'không rõ')
                + ' | Tổng: ' + Number(dh.tongTien).toLocaleString('vi-VN') + 'đ'
                + ' | Địa chỉ: ' + (dh.diaChi || 'chưa có')
                + ' | Ghi chú: ' + (dh.ghiChu || 'không có');
        }

        var systemPrompt = 'Bạn là nhân viên hỗ trợ khách hàng của nhà hàng Savora — một nhà hàng phong cách hiện đại tại Vinh, Nghệ An. '
            + 'Luôn trả lời bằng tiếng Việt, xưng "em" với khách, gọi khách là "anh/chị". '
            + 'Giọng điệu lịch sự, thân thiện, ngắn gọn (tối đa 3 câu). '
            + 'Chỉ trả lời về đơn hàng, menu, khuyến mãi của Savora. '
            + 'Nếu không chắc thì nói sẽ chuyển cho nhân viên hỗ trợ thêm.'
            + orderCtx;

        var messages = chatHistory.slice(-10); // giữ 10 tin gần nhất để tiết kiệm token

        fetch('/ai-chat', {
            method: 'POST',
            credentials: 'include',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                model: 'claude-sonnet-4-20250514',
                max_tokens: 300,
                system: systemPrompt,
                messages: messages
            })
        })
        .then(function(r) { return r.json(); })
        .then(function(d) {
            removeTyping();
            var reply = (d.content && d.content[0] && d.content[0].text) ? d.content[0].text.trim() : null;
            if (!reply) return;
            appendMsg(reply, now(), false);
            chatHistory.push({ role: 'assistant', content: reply });
            sendToWS('[Savora AI] ' + reply, 'TEXT');
        })
        .catch(function() {
            removeTyping();
        });
    }

    window.chatKey = function(e) {
        if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); chatSend(); }
    };
    window.chatResize = function(el) {
        el.style.height = 'auto';
        el.style.height = Math.min(el.scrollHeight, 100) + 'px';
    };

    // ── Typing indicator ──────────────────────────────────────────────
    function showAdminTyping() {
        var area = document.getElementById('chatMessages');
        var t = document.getElementById('chatTypingRow');
        if (t) return;
        var row = document.createElement('div');
        row.className = 'chat-row admin'; row.id = 'chatTypingRow';
        row.innerHTML = '<div class="chat-typing"><span></span><span></span><span></span></div>';
        area.appendChild(row);
        scrollBottom();
    }

    function removeTyping() {
        var t = document.getElementById('chatTypingRow');
        if (t) t.remove();
    }

    // ── Helpers ───────────────────────────────────────────────────────
	function appendMsg(text, time, isMe, loai) {
	        console.log('[appendMsg]', isMe, text);
	        var area = document.getElementById('chatMessages');
	        console.log('[appendMsg] area=', area, 'children before=', area ? area.children.length : 'NULL');
	        var row  = document.createElement('div');
	        row.className = 'chat-row ' + (isMe ? 'me' : 'admin');

	        var contentHtml;
	        if (loai === 'ORDER_CARD') {
	            try {
	                var order = (typeof text === 'object') ? text : JSON.parse(text);
	                var statusMap = {
	                    0:'⏳ Chờ xác nhận', 1:'✅ Đã xác nhận',
	                    2:'🍳 Đang chuẩn bị', 3:'🚴 Đang giao',
	                    4:'✔️ Hoàn thành',   5:'❌ Đã hủy'
	                };
	                var statusLabel = order.trangThaiLabel || statusMap[order.trangThai] || ('Trạng thái ' + order.trangThai);
	                var itemsHtml = (order.chiTietDonHang || []).map(function(ct) {
	                    return '<div class="cod-item">🍽 ' + escHtml(ct.tenMon)
	                         + ' <span class="cod-qty">x' + ct.soLuong + '</span>'
	                         + ' <span class="cod-price">' + Number(ct.donGia * ct.soLuong).toLocaleString('vi-VN') + '₫</span></div>';
	                }).join('');
	                contentHtml = '<div class="chat-bubble chat-bubble-me chat-order-detail-bubble">'
	                    + '<div class="cod-title">📦 Đơn #SV-' + order.donHangId + '</div>'
	                    + '<div class="cod-status">' + escHtml(statusLabel) + '</div>'
	                    + itemsHtml
	                    + '<div class="cod-total">💰 Tổng: <strong>' + Number(order.tongTien).toLocaleString('vi-VN') + '₫</strong></div>'
	                    + '</div>';
	            } catch(e) {
	                contentHtml = '<div class="chat-bubble chat-bubble-me">📦 Đơn hàng</div>';
	            }
	        } else if (loai === 'COMPLAINT_CARD') {
	            try {
	                var kn = (typeof text === 'object') ? text : JSON.parse(text);
	                var loaiBadgeColor = {
	                    'Thiếu món':'background:#fff7ed;color:#c2410c;',
	                    'Sai món':'background:#fef9c3;color:#a16207;',
	                    'Món bị nguội':'background:#f0f9ff;color:#0369a1;',
	                    'Đóng gói kém':'background:#f5f3ff;color:#6d28d9;',
	                    'Giao hàng quá lâu':'background:#fdf4ff;color:#9333ea;',
	                    'Khác':'background:#f1f5f9;color:#475569;'
	                };
	                var lbs = loaiBadgeColor[kn.loaiVanDe] || 'background:#f1f5f9;color:#475569;';
	                contentHtml = '<div style="background:#fff;border:1.5px solid #ea580c;border-radius:14px;padding:11px 14px;min-width:210px;max-width:280px;font-size:13px;display:inline-block;text-align:left;">'
	                    + '<div style="font-weight:700;color:#ea580c;font-size:13.5px;margin-bottom:4px;">📣 Khiếu nại đã gửi</div>'
	                    + '<div style="font-size:12px;color:#374151;margin-bottom:3px;">📦 Đơn: <strong style="color:#f26522;">' + escHtml(kn.maDonHang||'—') + '</strong></div>'
	                    + '<div style="font-size:12px;color:#374151;margin-bottom:6px;">Loại vấn đề: <span style="display:inline-block;padding:2px 8px;border-radius:999px;font-size:11px;font-weight:700;' + lbs + '">' + escHtml(kn.loaiVanDe||'Khác') + '</span></div>'
	                    + '<div style="font-size:11.5px;color:#15803d;background:#f0fdf4;border-radius:8px;padding:6px 10px;">✅ Đã ghi nhận — bộ phận hỗ trợ sẽ liên hệ bạn sớm nhất</div>'
	                    + '</div>';
	            } catch(e) {
	                contentHtml = '<div class="chat-bubble chat-bubble-me">📣 Đã gửi khiếu nại</div>';
	            }
	        } else if (loai === 'MON_TUVAN') {
	            try {
	                var mon = (typeof text === 'object') ? text : JSON.parse(text);
	                var imgSrc = mon.hinhAnh ? ('' + mon.hinhAnh) : '';
	                var stars = '';
	                var avg = parseFloat(mon.avg) || 0;
	                for (var i = 1; i <= 5; i++) stars += (i <= Math.round(avg) ? '★' : '☆');
	                contentHtml = '<div class="chat-tuvan-bubble">'
	                   + (imgSrc ? '<img src="' + escHtml(imgSrc) + '" style="width:100%;height:110px;object-fit:cover;border-radius:10px 10px 0 0;display:block;" onerror="this.style.display=\'none\'">' : '')
	                    + '<div style="padding:10px 12px;">'
	                    + '<div style="font-size:10px;font-weight:700;color:#f26522;text-transform:uppercase;margin-bottom:4px;">🍜 Yêu cầu tư vấn</div>'
	                    + '<div style="font-size:14px;font-weight:800;color:#1a1612;margin-bottom:5px;">' + escHtml(mon.tenMon || '') + '</div>'
	                    + '<div style="display:flex;justify-content:space-between;align-items:center;">'
	                    + '<span style="color:#f59e0b;font-size:13px;">' + stars + '</span>'
	                    + '<span style="font-size:13px;font-weight:800;color:#f26522;">' + escHtml(mon.gia || '') + '</span>'
	                    + '</div>'
	                    + '</div>'
	                    + '</div>';
	            } catch(e) {
	                contentHtml = '<div class="chat-bubble chat-bubble-me">🍜 Tư vấn món</div>';
	            }
	        } else {
	            contentHtml = '<div class="chat-bubble ' + (isMe ? 'chat-bubble-me' : 'chat-bubble-admin') + '">'
	                + escHtml(String(text)) + '</div>';
	        }

	        row.innerHTML = contentHtml + '<div class="chat-time">' + (time || '') + '</div>';
	        area.appendChild(row);
	        scrollBottom();
	    }

    function scrollBottom() {
        var area = document.getElementById('chatMessages');
        if (area) area.scrollTop = area.scrollHeight;
    }

    function showQuickWrap() {
        var el = document.getElementById('chatQuickWrap');
        if (el) el.style.display = '';
    }

    function bumpBadge() {
        var badge = document.getElementById('chatFabBadge');
        var cur   = parseInt(badge.textContent) || 0;
        badge.textContent = cur + 1;
        badge.classList.remove('hidden');
    }

    function clearBadge() {
        var badge = document.getElementById('chatFabBadge');
        badge.textContent = '0';
        badge.classList.add('hidden');
    }

    function markReadForCustomer() {
        var fd = new FormData();
        fd.append('action', 'daDoc');
        fd.append('email', MY_EMAIL);
        fetch(API, { method: 'POST', body: fd }).catch(function(){});
    }

    function now() {
        var d = new Date();
        return pad(d.getHours()) + ':' + pad(d.getMinutes());
    }
    function pad(n) { return n < 10 ? '0' + n : '' + n; }
    function fmtTime(raw) {
        if (!raw) return '';
        var d = new Date(raw);
        if (isNaN(d.getTime())) return raw;
        return pad(d.getHours()) + ':' + pad(d.getMinutes()) + ' ' + d.getDate() + '/' + (d.getMonth()+1);
    }
    function escHtml(s) {
        return (s || '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/\n/g,'<br>');
    }
    function escJ(s) { return (s || '').replace(/'/g,"\\'").replace(/"/g,'\\"'); }

    // ── Load unread khi trang mở ───────────────────────────────────
    function loadInitialUnread() {
        fetch(API + '?action=unread')
            .then(function(r) { return r.json(); })
            .then(function(d) {
                if (d.count > 0) {
                    var badge = document.getElementById('chatFabBadge');
                    badge.textContent = d.count;
                    badge.classList.remove('hidden');
                }
            }).catch(function() {});
    }

	function loadHistory() {
	    fetch(API + '?action=history')
	        .then(function(r) { return r.json(); })
	        .then(function(list) {
				console.log('[loadHistory] list.length=', list.length, list);
	            var area = document.getElementById('chatMessages');
	            area.innerHTML = '';
	            chatHistory = [];

	            if (list.length === 0) {
	                var row = document.createElement('div');
	                row.className = 'chat-row admin';
	                row.innerHTML = '<div class="chat-bubble chat-bubble-admin">Xin chào! Savora luôn sẵn sàng hỗ trợ bạn 😊<br>Bạn cần giúp gì hôm nay?</div><div class="chat-time">Savora</div>';
	                area.appendChild(row);
	            } else {
	                list.forEach(function(m) {
	                    var isMe = m.nguoiGui !== 'ADMIN';
	                    appendMsg(m.noiDung, m.thoiGian, isMe, m.loai || 'TEXT');
	                    chatHistory.push({ role: isMe ? 'user' : 'assistant', content: typeof m.noiDung === 'object' ? JSON.stringify(m.noiDung) : m.noiDung });
	                });
	                hideQuickWrap();
	            }
	            historyLoaded = true;
	            lastMsgCount = list.length;
				setTimeout(function() {
				    var area = document.getElementById('chatMessages');
				    area.scrollTop = 999999;
				}, 500);  // ← delay 100ms cho DOM render xong
				
	        }).catch(function() {});
	}

    // ── Plus menu toggle ──────────────────────────────────────────
    window.togglePlusMenu = function(e) {
        e.stopPropagation();
        var menu = document.getElementById('chatPlusMenu');
        var btn  = document.querySelector('.chat-plus-btn');
        var open = menu.classList.toggle('open');
        btn.classList.toggle('active', open);
    };
    window.closePlusMenu = function() {
        var menu = document.getElementById('chatPlusMenu');
        var btn  = document.querySelector('.chat-plus-btn');
        if (menu) menu.classList.remove('open');
        if (btn)  btn.classList.remove('active');
    };
    document.addEventListener('click', function(e) {
        var menu = document.getElementById('chatPlusMenu');
        if (menu && menu.classList.contains('open')) {
            if (!menu.contains(e.target) && !e.target.closest('.chat-plus-btn')) {
                closePlusMenu();
            }
        }
    });

    // ── Start ─────────────────────────────────────────────────────────
    // ── Lấy top món 5 sao rồi hỏi AI ─────────────────────────────────
  function loadTopRatedAndShow() {
    var base = '';
    fetch(base + '/chat?action=topRated')
        .then(function(r) { return r.json(); })
        .then(function(data) {
            removeTyping();
            var area = document.getElementById('chatMessages');

            if (!data || !data.length) {
                appendMsg('Hiện chưa có dữ liệu đánh giá món ăn 🙏', now(), false);
                return;
            }

            // Bubble giới thiệu
            var intro = document.createElement('div');
            intro.className = 'chat-row admin';
            intro.innerHTML = '<div class="chat-bubble chat-bubble-admin">'
                + '🌟 Đây là top món được yêu thích nhất tại Savora!<br>'
                + 'Bấm vào món để hỏi thêm hoặc đặt ngay nhé 😊'
                + '</div><div class="chat-time">' + now() + '</div>';
            area.appendChild(intro);

            // Hiển thị từng card món
            data.forEach(function(mon) {
                var avg = parseFloat(mon.avg);
                var stars = '';
                for (var s = 1; s <= 5; s++) {
                    stars += s <= Math.round(avg) ? '⭐' : '☆';
                }
                var gia = mon.giaBan
                    ? Number(mon.giaBan).toLocaleString('vi-VN') + '₫'
                    : '';
                 // ── Ảnh đầy đủ URL để gửi qua WS ──
                    var imgUrl = mon.hinhAnh ? (base + mon.hinhAnh) : '';

                    // ── Card hiển thị phía khách (sidebar chat) ──
                    var imgHtml = imgUrl
                        ? '<div class="mon-card-img-wrap">'
                          + '<img class="mon-card-img" src="' + imgUrl + '" alt="' + escHtml(mon.tenMon) + '">'
                          + '<span class="mon-card-img-badge">⭐ ' + avg.toFixed(1) + '</span>'
                          + '</div>'
                        : '<div class="mon-card-img-placeholder">🍽</div>';

                    var row = document.createElement('div');
                    row.className = 'chat-row admin';

                    var card = document.createElement('div');
                    card.className = 'mon-card';
                    card.innerHTML =
                        imgHtml
                        + '<div class="mon-card-info">'
                        + '<div class="mon-card-name">' + escHtml(mon.tenMon) + '</div>'
                        + '<div class="mon-card-stars">' + stars + ' ' + avg.toFixed(1) + '</div>'
                        + '<div class="mon-card-count">👥 ' + mon.count + ' đánh giá</div>'
                        + (gia ? '<div class="mon-card-price">' + gia + '</div>' : '')
                        + '<div class="mon-card-btn">Tư vấn ngay →</div>'
                        + '</div>';

                    // Bấm vào → hiện bubble có ảnh + gửi WS loại MON_TUVAN
                    card.addEventListener('click', (function(monRef, avgRef, imgRef, giaRef) {
                        return function() {
                            var area = document.getElementById('chatMessages');

                            // 1. Hiện bubble đẹp có ảnh phía khách
                            var reqRow = document.createElement('div');
                            reqRow.className = 'chat-row me';
                            var imgPart = imgRef
                                ? '<img class="ctb-img" src="' + imgRef + '" alt="' + escHtml(monRef.tenMon) + '">'
                                : '<div class="ctb-img-placeholder">🍽</div>';
                            reqRow.innerHTML =
                                '<div class="chat-tuvan-bubble">'
                                + imgPart
                                + '<div class="ctb-body">'
                                + '<div class="ctb-label">Yêu cầu tư vấn</div>'
                                + '<div class="ctb-name">' + escHtml(monRef.tenMon) + '</div>'
                                + '<div class="ctb-meta">⭐ ' + avgRef.toFixed(1) + ' · 👥 ' + monRef.count + ' đánh giá'
                                + (giaRef ? ' · ' + giaRef : '') + '</div>'
                                + '</div></div>'
                                + '<div class="chat-time">' + now() + '</div>';
                            area.appendChild(reqRow);

                            // 2. Gửi qua WebSocket — loại MON_TUVAN, kèm JSON để admin render card
                            var payload = JSON.stringify({
                                tenMon:   monRef.tenMon,
                                avg:      avgRef.toFixed(1),
                                count:    monRef.count,
                                gia:      giaRef || '',
                                hinhAnh:  imgRef || ''
                            });
                            sendToWS(payload, 'MON_TUVAN');
                            chatHistory.push({ role: 'user', content: '🍜 Tôi muốn tư vấn thêm về món: ' + monRef.tenMon });

                            // 3. AI auto reply
                            showAdminTyping();
                            sendToAI('🍜 Tôi muốn tư vấn thêm về món: ' + monRef.tenMon
                                + ' (' + avgRef.toFixed(1) + ' sao, ' + monRef.count + ' đánh giá)');
                            scrollBottom();
                        };
                    })(mon, avg, imgUrl, gia));
                row.appendChild(card);
                var timeEl = document.createElement('div');
                timeEl.className = 'chat-time';
                timeEl.textContent = now();
                row.appendChild(timeEl);
                area.appendChild(row);
            });

            scrollBottom();
        })
        .catch(function() {
            removeTyping();
            appendMsg('Không thể tải dữ liệu món ăn lúc này 🙏', now(), false);
        });
}
    connectWS();
    loadInitialUnread();
})();
// ── Biến trạng thái modal ──────────────────────────────────────────
var _admOrderId   = null;
var _admOrderData = null;

// ── Mở modal sau khi giao hàng (xác nhận nhận hàng) ──────────────
function openAfterDeliveryModal(donHangId, btn) {
    // Xác nhận nhận hàng ngay
    confirmReceived(donHangId);
    // Sau khi xác nhận, không cần mở modal nữa — UI sẽ re-render hiện 2 nút
}

// ── Mở modal đánh giá ─────────────────────────────────────────────
function openDanhGiaModal(donHangId) {
    _admOrderId = donHangId;

    var order = null;
    if (typeof allOrders !== 'undefined') {
        for (var i = 0; i < allOrders.length; i++) {
            if (allOrders[i].donHangId == donHangId) { order = allOrders[i]; break; }
        }
    }
    // Fallback: tìm trong ordersData
    if (!order && typeof ordersData !== 'undefined') {
        for (var i = 0; i < ordersData.length; i++) {
            if (ordersData[i].donHangId == donHangId) { order = ordersData[i]; break; }
        }
    }
    _admOrderData = order;

    document.getElementById('adm-order-id').textContent = donHangId;

    // Build rating items
    var ratingHtml = '';
    if (order && order.chiTietDonHang && order.chiTietDonHang.length > 0) {
        order.chiTietDonHang.forEach(function(ct) {
            var imgSrc = ct.hinhAnh
                ? ('' + ct.hinhAnh)
                : '/images/default-food.png';
            var itemKey = donHangId + '_' + ct.monAnId;
            var daDanhGia = reviewedOrders[itemKey] || !!(ct.daDanhGia);
            if (daDanhGia) {
                ratingHtml +=
                    '<div style="display:flex;gap:12px;align-items:center;margin-bottom:12px;padding:10px;background:#f0fdf4;border-radius:10px;">' +
                      '<img src="' + escHtml(imgSrc) + '" style="width:44px;height:44px;border-radius:8px;object-fit:cover;" onerror="this.src=\'/images/default-food.png\'">' +
                      '<div style="flex:1;">' +
                        '<div style="font-size:13px;font-weight:600;">' + escHtml(ct.tenMon || 'Món ăn') + '</div>' +
                        '<div style="font-size:12px;color:#16a34a;font-weight:600;margin-top:2px;">✅ Đã đánh giá</div>' +
                      '</div>' +
                    '</div>';
            } else {
                ratingHtml +=
                    '<div style="margin-bottom:16px;padding-bottom:16px;border-bottom:1px solid #f5f5f5;" id="modal-irating-' + itemKey + '">' +
                      '<div style="display:flex;gap:12px;align-items:flex-start;">' +
                        '<img src="' + escHtml(imgSrc) + '" style="width:52px;height:52px;border-radius:10px;object-fit:cover;flex-shrink:0;" onerror="this.src=\'/images/default-food.png\'">' +
                        '<div style="flex:1;">' +
                          '<div style="font-size:14px;font-weight:600;margin-bottom:8px;">' + escHtml(ct.tenMon || 'Món ăn') + '</div>' +
                          '<div style="font-size:12px;color:#888;margin-bottom:6px;">Bạn hài lòng với món này chứ?</div>' +
                          '<div class="star-row" id="adm-stars-' + itemKey + '" style="margin-bottom:8px;">' +
                            [1,2,3,4,5].map(function(s){
                                return '<button class="star-btn" data-val="' + s + '" onclick="setItemStars(\'' + itemKey + '\',' + s + ')">★</button>';
                            }).join('') +
                          '</div>' +
                          '<textarea class="review-note" id="reviewnote-' + itemKey + '" rows="2"' +
                            ' placeholder="Nhận xét của bạn (tùy chọn)..." style="margin-top:4px;font-size:12px;width:100%;border:1px solid #e5e7eb;border-radius:8px;padding:8px;resize:none;font-family:inherit;"></textarea>' +
                          '<div style="font-size:10px;color:#bbb;text-align:right;margin-top:2px;" id="rn-count-' + itemKey + '">0/500</div>' +
                          '<button onclick="submitItemReviewModal(' + donHangId + ',' + ct.monAnId + ',\'' + itemKey + '\')" style="' +
                            'margin-top:8px;padding:8px 16px;font-size:13px;border-radius:8px;border:none;' +
                            'background:#f26522;color:#fff;font-weight:700;cursor:pointer;width:100%;">' +
                            '<i class="bi bi-send"></i> Gửi đánh giá' +
                          '</button>' +
                        '</div>' +
                      '</div>' +
                    '</div>';
            }
        });
    } else {
        ratingHtml = '<div style="text-align:center;color:#aaa;padding:20px 0;">Không có món để đánh giá</div>';
    }
    document.getElementById('adm-items-rating').innerHTML = ratingHtml;

    // Thêm counter cho textarea
    document.querySelectorAll('[id^="reviewnote-"]').forEach(function(ta) {
        var key = ta.id.replace('reviewnote-', '');
        var counter = document.getElementById('rn-count-' + key);
        if (counter) {
            ta.addEventListener('input', function() {
                counter.textContent = ta.value.length + '/500';
            });
        }
    });

    // Hiển thị modal đánh giá (tab rating)
    document.getElementById('adm-modal-icon').textContent = '⭐';
    document.getElementById('adm-modal-title').textContent = 'Đánh giá đơn hàng #' + donHangId;
    document.getElementById('adm-panel-rating').style.display = 'block';
    document.getElementById('adm-panel-complaint').style.display = 'none';
    // Ẩn tab bar — chỉ hiện panel rating
    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = 'none';
    document.getElementById('modalAfterDelivery').style.display = 'flex';
    document.body.style.overflow = 'hidden';
}

// ── Mở modal báo vấn đề ──────────────────────────────────────────
function openComplaintModal(donHangId) {
    _admOrderId = donHangId;
    document.getElementById('adm-order-id').textContent = donHangId;

    // Reset form
    document.querySelectorAll('input[name="adm-loai-van-de"]').forEach(function(r){ r.checked = false; });
    document.getElementById('adm-complaint-mota').value = '';
    document.getElementById('adm-img-input').value = '';
    document.getElementById('adm-img-preview-wrap').style.display = 'none';
    document.getElementById('adm-img-hint').style.display = 'block';
    admHighlightRadio();

    // Ẩn tab bar — chỉ hiện panel complaint
    document.getElementById('adm-modal-icon').textContent = '🚩';
    document.getElementById('adm-modal-title').textContent = 'Báo vấn đề với đơn hàng #' + donHangId;
    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = 'none';
    document.getElementById('adm-panel-rating').style.display = 'none';
    document.getElementById('adm-panel-complaint').style.display = 'block';
    document.getElementById('modalAfterDelivery').style.display = 'flex';
    document.body.style.overflow = 'hidden';
}

// ── Submit đánh giá từ modal ──────────────────────────────────────
function submitItemReviewModal(donHangId, monAnId, itemKey) {
    var stars = starSelections[itemKey] || 0;
    if (!stars) { showToast('⭐ Vui lòng chọn số sao!'); return; }
    var noteEl = document.getElementById('reviewnote-' + itemKey);
    var note = noteEl ? noteEl.value : '';

    var params = new URLSearchParams();
    params.append('action',    'danhGia');
    params.append('donHangId', donHangId);
    params.append('monAnId',   monAnId);
    params.append('soSao',     stars);
    params.append('ghiChu',    note);

    fetch('/orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params.toString()
    })
    .then(function(r) { return r.json(); })
    .then(function(res) {
        if (res && res.status === 'ok') {
            reviewedOrders[itemKey] = true;
            localStorage.setItem('reviewedOrders', JSON.stringify(reviewedOrders));
            var wrap = document.getElementById('modal-irating-' + itemKey);
            if (wrap) {
                wrap.innerHTML =
                    '<div style="display:flex;gap:10px;align-items:center;padding:10px;background:#f0fdf4;border-radius:10px;">' +
                    '<span style="font-size:22px;">✅</span>' +
                    '<div style="font-size:13px;color:#16a34a;font-weight:700;">Cảm ơn bạn đã đánh giá ' + stars + ' sao!</div>' +
                    '</div>';
            }
            // Inject ngay vào placeholder trên order card (không cần reload)
            var placeholder = document.getElementById('item-review-' + itemKey);
            if (placeholder) {
                var filledS = '★'.repeat(stars) + '☆'.repeat(5 - stars);
                var noteVal = noteEl ? noteEl.value.trim() : '';
                var inlineHtml = '<div style="display:flex;flex-direction:column;gap:4px;">'
                    + '<div style="display:flex;align-items:center;gap:6px;font-size:12px;">'
                    + '<span style="color:#f59e0b;letter-spacing:1px;font-size:13px;">' + filledS + '</span>'
                    + '<span style="color:#9ca3af;">Bạn</span>'
                    + '</div>';
                if (noteVal) {
                    inlineHtml += '<div style="font-size:12px;color:#374151;font-style:italic;">"' + escHtml(noteVal) + '"</div>';
                }
                inlineHtml += '</div>';
                placeholder.innerHTML = inlineHtml;
            }
            // Kiểm tra xem còn món nào chưa đánh giá không
            var remaining = document.querySelectorAll('[id^="modal-irating-"] button');
            if (remaining.length === 0) {
                setTimeout(function() {
                    closeAfterDeliveryModal();
                    showToast('🌟 Cảm ơn bạn đã đánh giá!');
                    var activeTab = document.querySelector('.stab.active');
                    var status = activeTab ? parseInt(activeTab.getAttribute('data-status')) : -1;
                    filterStatus(status, activeTab);
                }, 1200);
            }
        } else {
            showToast('❌ Gửi đánh giá thất bại, vui lòng thử lại!');
        }
    })
    .catch(function() {
        showToast('❌ Lỗi kết nối, vui lòng thử lại!');
    });
}

// ── Legacy stub ───────────────────────────────────────────────────
function openAfterDeliveryModalFull(donHangId, btn) {
    openDanhGiaModal(donHangId);
}

function closeAfterDeliveryModal() {
    document.getElementById('modalAfterDelivery').style.display = 'none';
    document.body.style.overflow = '';
    document.getElementById('adm-panel-kn-view').style.display = 'none';
    // Restore tab bar for future use
    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = '';
}

// Đóng khi click ngoài
document.getElementById('modalAfterDelivery').addEventListener('click', function(e) {
    if (e.target === this) closeAfterDeliveryModal();
});

// ── Chuyển tab ────────────────────────────────────────────────────
function switchAdmTab(tab) {
    var isRating = (tab === 'rating');
    document.getElementById('adm-panel-rating').style.display    = isRating ? 'block' : 'none';
    document.getElementById('adm-panel-complaint').style.display = isRating ? 'none'  : 'block';

    var tR = document.getElementById('adm-tab-rating');
    var tC = document.getElementById('adm-tab-complaint');
    tR.style.color       = isRating ? '#f26522' : '#888';
    tR.style.borderBottom= isRating ? '3px solid #f26522' : '3px solid transparent';
    tR.style.fontWeight  = isRating ? '700' : '600';
    tC.style.color       = isRating ? '#888' : '#f26522';
    tC.style.borderBottom= isRating ? '3px solid transparent' : '3px solid #f26522';
    tC.style.fontWeight  = isRating ? '600' : '700';
}

// ── Highlight radio đang chọn ─────────────────────────────────────
function admHighlightRadio() {
    document.querySelectorAll('input[name="adm-loai-van-de"]').forEach(function(r) {
        var lbl = r.closest('label');
        if (r.checked) {
            lbl.style.borderColor  = '#f26522';
            lbl.style.background   = '#fff8f3';
        } else {
            lbl.style.borderColor  = '#e8e8e8';
            lbl.style.background   = '#fff';
        }
    });
}

// ── Preview ảnh đính kèm ──────────────────────────────────────────
function admPreviewImg(input) {
    var file = input.files[0];
    if (!file) return;
    var reader = new FileReader();
    reader.onload = function(e) {
        document.getElementById('adm-img-preview').src = e.target.result;
        document.getElementById('adm-img-preview-wrap').style.display = 'block';
        document.getElementById('adm-img-hint').style.display = 'none';
    };
    reader.readAsDataURL(file);
}

// ── Gửi khiếu nại ────────────────────────────────────────────────
function submitComplaint() {
    var loai = document.querySelector('input[name="adm-loai-van-de"]:checked');
    if (!loai) {
        showToast('⚠️ Vui lòng chọn loại vấn đề!');
        return;
    }
    var moTa    = document.getElementById('adm-complaint-mota').value.trim();
    var imgFile = document.getElementById('adm-img-input').files[0];

    var form = new FormData();
    form.append('action',       'gui-khieunai');
    form.append('maDonHang',    'DH' + _admOrderId);
    form.append('loaiVanDe',    loai.value);
    form.append('moTa',         moTa);
    if (imgFile) form.append('hinhAnh', imgFile);

    var savedOrderId = _admOrderId;
    var savedLoai    = loai.value;
    var savedMoTa    = moTa;

    fetch('/orders', {
        method: 'POST',
        body: form
    })
    .then(function(r) { return r.text(); })
    .then(function(text) {
        console.log('[KhieuNai] raw:', text);
        var result;
        try { result = JSON.parse(text); } catch(e) {
            console.error('[KhieuNai] parse lỗi:', text);
            showToast('❌ Lỗi phản hồi server'); return;
        }
        if (!result || result.status !== 'ok') {
            showToast('❌ ' + (result && result.message ? result.message : 'Gửi khiếu nại thất bại'));
            return;
        }
        // Lưu trạng thái đã khiếu nại vào localStorage
        var now = new Date();
        var thoiGian = now.toLocaleDateString('vi-VN') + ' ' + now.toLocaleTimeString('vi-VN', {hour:'2-digit',minute:'2-digit'});
        complaintOrders[savedOrderId] = { loai: savedLoai, moTa: savedMoTa, thoiGian: thoiGian };
        localStorage.setItem('complaintOrders', JSON.stringify(complaintOrders));

        // Gửi WS để admin thấy (nếu WebSocket đang kết nối)
        try {
            var knPayload = JSON.stringify({ maDonHang: 'DH' + savedOrderId, loaiVanDe: savedLoai });
            if (typeof sendToWS === 'function') sendToWS(knPayload, 'COMPLAINT_CARD');
        } catch(e) { console.warn('WS không khả dụng:', e); }

        // Đánh dấu để loadHistory() tự reload khi khách mở chat lại
       historyLoaded = false;
        if (typeof isOpen !== 'undefined' && isOpen) { setTimeout(function() { loadHistory(); }, 600); }


        closeAfterDeliveryModal();
        showComplaintThankModal(savedOrderId, savedLoai, savedMoTa, thoiGian);
        try {
            var activeTab = document.querySelector('.stab.active');
            var status = activeTab ? parseInt(activeTab.getAttribute('data-status')) : -1;
            filterStatus(status, activeTab);
        } catch(e) {
            console.warn('filterStatus lỗi:', e);
        }
    })
    .catch(function(err) {
        console.error('[KhieuNai] Lỗi fetch:', err);
        showToast('❌ Lỗi kết nối, vui lòng thử lại!');
    });
}

// ── Modal cảm ơn sau khi gửi khiếu nại ──────────────────────
function showComplaintThankModal(orderId, loai, moTa, thoiGian) {
    document.getElementById('adm-order-id').textContent = orderId;
    document.getElementById('adm-modal-icon').textContent = '';
    document.getElementById('adm-modal-title').textContent = '';
    var panel = document.getElementById('adm-panel-complaint');
    panel.innerHTML =
        '<div style="display:flex;flex-direction:column;align-items:center;gap:0;padding:0;text-align:center;overflow:hidden;border-radius:16px;">' +

        // ── Header gradient ──
        '<div style="width:100%;background:linear-gradient(135deg,#f26522 0%,#ff8c4b 100%);padding:32px 24px 28px;display:flex;flex-direction:column;align-items:center;gap:10px;">' +
        '<div style="width:72px;height:72px;background:rgba(255,255,255,0.2);border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:36px;backdrop-filter:blur(4px);">🙏</div>' +
        '<div style="font-size:19px;font-weight:800;color:#fff;margin-top:4px;letter-spacing:-0.3px;">Cảm ơn bạn đã phản ánh!</div>' +
        '<div style="font-size:13px;color:rgba(255,255,255,0.88);line-height:1.6;">Khiếu nại <strong style="color:#fff;">#' + orderId + '</strong> đã được ghi nhận thành công</div>' +
        '</div>' +

        // ── Body ──
        '<div style="width:100%;padding:20px 20px 24px;display:flex;flex-direction:column;gap:12px;">' +

        // Thông tin vấn đề
        '<div style="background:linear-gradient(135deg,#fff8f3 0%,#fff3e6 100%);border:1.5px solid #fde0c4;border-radius:14px;padding:14px 16px;text-align:left;">' +
        '<div style="display:flex;align-items:center;gap:8px;margin-bottom:8px;">' +
        '<div style="width:28px;height:28px;background:#f26522;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:14px;flex-shrink:0;">⚠️</div>' +
        '<div style="font-size:11px;font-weight:700;color:#9a5c2a;text-transform:uppercase;letter-spacing:.6px;">Vấn đề đã ghi nhận</div>' +
        '</div>' +
        '<div style="font-size:14px;font-weight:800;color:#f26522;margin-bottom:' + (moTa ? '6px' : '0') + ';">' + escHtml(loai) + '</div>' +
        (moTa ? '<div style="font-size:12.5px;color:#6b4c2a;font-style:italic;line-height:1.6;padding:8px 10px;background:rgba(255,255,255,0.7);border-radius:8px;">"' + escHtml(moTa) + '"</div>' : '') +
        '</div>' +

        // Thời gian
        '<div style="display:flex;align-items:center;justify-content:center;gap:6px;padding:8px 14px;background:#f9fafb;border-radius:10px;border:1px solid #e5e7eb;">' +
        '<span style="font-size:13px;">🕐</span>' +
        '<span style="font-size:12px;color:#6b7280;font-weight:500;">Gửi lúc ' + thoiGian + '</span>' +
        '</div>' +

        // Thông báo xử lý
        '<div style="display:flex;align-items:flex-start;gap:10px;padding:12px 14px;background:linear-gradient(135deg,#f0fdf4,#dcfce7);border:1.5px solid #bbf7d0;border-radius:12px;text-align:left;">' +
        '<div style="font-size:18px;flex-shrink:0;margin-top:1px;">✅</div>' +
        '<div style="font-size:12.5px;color:#15803d;line-height:1.6;font-weight:500;">Bộ phận hỗ trợ sẽ <strong>liên hệ với bạn trong 24 giờ</strong> để xử lý vấn đề này.</div>' +
        '</div>' +

        // Nút đóng
        '<button onclick="closeAfterDeliveryModal()" style="margin-top:4px;width:100%;padding:13px;border-radius:12px;border:none;background:linear-gradient(135deg,#f26522,#ff8c4b);color:#fff;font-size:14px;font-weight:700;cursor:pointer;letter-spacing:.2px;box-shadow:0 4px 16px rgba(242,101,34,0.35);transition:opacity .2s;" onmouseover="this.style.opacity=\'0.9\'" onmouseout="this.style.opacity=\'1\'">Đã hiểu, đóng lại</button>' +

        '</div>' + // end body
        '</div>'; // end wrapper

    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = 'none';
    document.getElementById('adm-panel-rating').style.display = 'none';
    panel.style.display = 'block';
    document.getElementById('modalAfterDelivery').style.display = 'flex';
    document.body.style.overflow = 'hidden';
}

// ── Xem lại khiếu nại đã gửi ────────────────────────────────
function openXemKhieuNaiModal(orderId) {
    document.getElementById('adm-order-id').textContent = orderId;
    document.getElementById('adm-modal-icon').textContent = '📋';
    document.getElementById('adm-modal-title').textContent = 'Khiếu nại đơn #' + orderId;
    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = 'none';
    document.getElementById('adm-panel-rating').style.display    = 'none';
    document.getElementById('adm-panel-complaint').style.display = 'none';
    var kvPanel = document.getElementById('adm-panel-kn-view');
    kvPanel.style.display = 'block';
    kvPanel.innerHTML = '<div style="padding:24px;text-align:center;color:#6b7280;">Đang tải...</div>';
    document.getElementById('modalAfterDelivery').style.display = 'flex';
    document.body.style.overflow = 'hidden';

    fetch('/orders?action=xem-khieunai&maDonHang=DH' + orderId)
    .then(function(r) { return r.json(); })
    .then(function(data) {
        var trangThai = data.trangThai || '';
        var phanHoi   = data.phanHoi   || '';
        var html = '<div style="display:flex;flex-direction:column;gap:14px;padding:4px;">';

        // Loại vấn đề
        html += '<div style="background:#fff7ed;border:1.5px solid #f5a623;border-radius:10px;padding:14px 16px;">'
            + '<div style="font-size:12px;color:#9ca3af;margin-bottom:6px;">Loại vấn đề</div>'
            + '<div style="font-size:14px;font-weight:700;color:#f26522;">' + escHtml(data.loaiVanDe || '') + '</div>'
            + '</div>';

        if (trangThai === 'Đã giải quyết') {
            var parts      = phanHoi.split(' — ');
            var phuongThuc = parts[0].trim() || 'Khiếu nại đã được xử lý';
            var ghiChu     = parts.slice(1).join(' — ').trim();
            html += '<div style="background:#f0fdf4;border:1.5px solid #22c55e;border-radius:10px;padding:14px 16px;">'
                + '<div style="font-size:12px;color:#15803d;font-weight:700;margin-bottom:8px;">✅ Kết quả xử lý</div>'
                + '<div style="font-size:13.5px;font-weight:700;color:#166534;">' + escHtml(phuongThuc) + '</div>'
                + (ghiChu ? '<div style="font-size:12.5px;color:#374151;margin-top:6px;padding:8px 10px;background:rgba(255,255,255,0.7);border-radius:8px;line-height:1.6;">📝 ' + escHtml(ghiChu) + '</div>' : '')
                + '</div>';
        } else if (trangThai === 'Từ chối xử lý') {
            html += '<div style="background:#fef2f2;border:1.5px solid #fca5a5;border-radius:10px;padding:14px 16px;">'
                + '<div style="font-size:12px;color:#dc2626;font-weight:700;margin-bottom:6px;">🚫 Lý do từ chối</div>'
                + '<div style="font-size:13.5px;color:#374151;line-height:1.6;">' + escHtml(phanHoi || '(Không có lý do)') + '</div>'
                + '</div>';
        } else {
            html += '<div style="background:#eff6ff;border:1.5px solid #93c5fd;border-radius:10px;padding:14px 16px;">'
                + '<div style="font-size:12px;color:#1d4ed8;font-weight:700;margin-bottom:6px;">⚙️ Trạng thái</div>'
                + '<div style="font-size:13.5px;color:#374151;">' + escHtml(trangThai || 'Đang xử lý') + '</div>'
                + '</div>';
        }

        html += '<div style="font-size:12px;color:#9ca3af;text-align:center;">🕐 Đã gửi lúc ' + escHtml(data.thoiGian || '') + '</div>'
            + '<button onclick="closeAfterDeliveryModal()" style="padding:11px;border-radius:10px;border:none;background:#f26522;color:#fff;font-size:14px;font-weight:700;cursor:pointer;width:100%;">Đóng</button>'
            + '</div>';

        kvPanel.innerHTML = html;
    })
    .catch(function() {
        kvPanel.innerHTML = '<div style="padding:24px;text-align:center;color:#dc2626;">❌ Không thể tải thông tin khiếu nại.</div>';
    });
}
// ── Xem đánh giá tổng hợp sau khi đã đánh giá hết ──────────
function openXemDanhGiaModal(orderId) {
    var order = ordersData.find(function(o){ return o.donHangId == orderId; });
    document.getElementById('adm-order-id').textContent = orderId;
    document.getElementById('adm-modal-icon').textContent = '⭐';
    document.getElementById('adm-modal-title').textContent = 'Đánh giá đơn #' + orderId;
    var panelR = document.getElementById('adm-panel-rating');
    var items  = (order && order.chiTietDonHang) ? order.chiTietDonHang : [];
    var html   = '<div style="display:flex;flex-direction:column;gap:12px;padding:16px;">';
    if (items.length === 0) {
        html += '<div style="text-align:center;color:#9ca3af;padding:20px;">Không có dữ liệu đánh giá.</div>';
    }
    items.forEach(function(ct) {
        var imgSrc = ct.hinhAnh
            ? ('' + ct.hinhAnh)
            : '/images/default-food.png';
        html += '<div style="background:#fafafa;border:1px solid #e5e7eb;border-radius:12px;padding:12px;display:flex;gap:10px;">';
        html += '<img src="' + escHtml(imgSrc) + '" style="width:48px;height:48px;object-fit:cover;border-radius:8px;flex-shrink:0;" onerror="this.src=\'/images/default-food.png\'">';
        html += '<div style="flex:1;min-width:0;">';
        html += '<div style="font-size:13px;font-weight:700;color:#1a1612;margin-bottom:4px;">' + escHtml(ct.tenMon || 'Món ăn') + '</div>';
        if (ct.soSao) {
            var fs = '★'.repeat(ct.soSao) + '☆'.repeat(5 - ct.soSao);
            html += '<div style="color:#f59e0b;font-size:14px;">' + fs + '</div>';
        }
        if (ct.ghiChuDanhGia && ct.ghiChuDanhGia.trim()) {
            html += '<div style="font-size:12px;color:#374151;margin-top:4px;font-style:italic;">"'  + escHtml(ct.ghiChuDanhGia) + '"</div>';
        }
        if (ct.phanHoi && ct.phanHoi.trim()) {
            html += '<div style="font-size:12px;color:#ea580c;background:#fff7ed;border-left:3px solid #ea580c;padding:5px 10px;border-radius:4px;margin-top:6px;">' +
                    '💬 <strong>Phản hồi:</strong> ' + escHtml(ct.phanHoi) + '</div>';
        }
        html += '</div></div>';
    });
    html += '<button onclick="closeAfterDeliveryModal()" style="padding:11px;border-radius:10px;border:none;background:#f26522;color:#fff;font-size:14px;font-weight:700;cursor:pointer;">Đóng</button>';
    html += '</div>';
    panelR.innerHTML = html;
    panelR.style.display = 'block';
    document.getElementById('adm-panel-complaint').style.display = 'none';
    var tabBar = document.querySelector('#modalAfterDelivery .adm-tabs');
    if (tabBar) tabBar.style.display = 'none';
    document.getElementById('modalAfterDelivery').style.display = 'flex';
    document.body.style.overflow = 'hidden';
}
// app.js

function escapeHtml(unsafe){
    return String(unsafe)
        .replace(/&/g,"&amp;")
        .replace(/</g,"&lt;")
        .replace(/>/g,"&gt;")
        .replace(/"/g,"&quot;")
        .replace(/'/g,"&#039;");
}

function nowTime(){ return new Date().toLocaleTimeString([], {hour:"2-digit",minute:"2-digit"}); }

function appendMessage(type,text,ts){
    const chat=document.getElementById("chat");
    const row=document.createElement("div");
    row.className=`msg-row ${type}`;
    const bubble=document.createElement("div");
    bubble.className=`bubble ${type}`;
    bubble.innerHTML=`${escapeHtml(text)}<span class="timestamp">${escapeHtml(ts||nowTime())}</span>`;
    row.appendChild(bubble);
    chat.appendChild(row);
    chat.scrollTop=chat.scrollHeight;
}

function appendTyping(){
    const chat=document.getElementById("chat");
    const row=document.createElement("div");
    row.className="msg-row bot";
    row.id="typingRow";
    row.innerHTML=`<div class="bubble bot"><span class="typing"><span></span><span></span><span></span></span></div>`;
    chat.appendChild(row);
    chat.scrollTop=chat.scrollHeight;
}

function removeTyping(){ const row=document.getElementById("typingRow"); if(row) row.remove(); }

function setBusy(busy){
    document.getElementById("q").disabled=busy;
    document.getElementById("sendBtn").disabled=busy;
}

async function send(){
    const input=document.getElementById("q");
    const q=input.value.trim();
    if(!q) return;
    input.value="";
    appendMessage("user",q);
    setBusy(true);
    appendTyping();

    try{
        const res=await fetch("/api/ask",{
            method:"POST",
            headers:{"Content-Type":"application/json"},
            body:JSON.stringify({question:q})
        });
        if(!res.ok) throw new Error(`HTTP ${res.status}`);
        const data=await res.json();
        removeTyping();
        appendMessage("bot",data.answer);
    }catch(e){
        removeTyping();
        appendMessage("bot","Désolé, une erreur est survenue. Réessayez dans un instant.");
    }finally{ setBusy(false); input.focus(); }
}

function prefill(text){ const input=document.getElementById("q"); input.value=text; input.focus(); }

function newChat(){
    document.getElementById("chat").innerHTML="";
    appendMessage("bot","Bonjour ! Nouvelle conversation commencée.",nowTime());
}

// charger historique au démarrage
async function loadHistory(){
    const r = await fetch("/api/admin/history");
    if(!r.ok) return;
    const data=await r.json();
    const chat=document.getElementById("chat");
    chat.innerHTML="";
    data.forEach(h=>appendMessage("user",h.question,h.timestamp));
    data.forEach(h=>appendMessage("bot",h.answer,h.timestamp));
}

document.addEventListener("keydown",(e)=>{
    if(e.key==="Enter"&&e.target?.id==="q") send();
});

loadHistory();
appendMessage("bot","Bonjour ! Comment puis-je vous aider aujourd’hui ?",nowTime());
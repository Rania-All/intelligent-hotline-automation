async function loadHistory(){
    try{
        const r = await fetch("/api/admin/history");
        if(!r.ok) throw new Error(`HTTP ${r.status}`);

        const data = await r.json();
        const tbody = document.querySelector("#historyTable tbody");
        tbody.innerHTML = "";

        if(data.length === 0){
            tbody.innerHTML = "<tr><td colspan='4' style='text-align:center;'>Aucune conversation enregistrée</td></tr>";
            return;
        }

        data.forEach(h => {
            const row = document.createElement("tr");
            row.innerHTML = `
                <td>${h.timestamp}</td>
                <td>${h.question}</td>
                <td>${h.answer}</td>
                <td>${(h.confidence * 100).toFixed(1)}%</td>
            `;
            tbody.appendChild(row);
        });
    } catch(e){
        console.error(e);
        const tbody = document.querySelector("#historyTable tbody");
        tbody.innerHTML = "<tr><td colspan='4' style='text-align:center;color:red;'>Erreur lors du chargement de l'historique</td></tr>";
    }
}

document.addEventListener("DOMContentLoaded", loadHistory);
import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import "./styles.css";

const gateway = import.meta.env.VITE_GATEWAY_URL || "http://localhost:8080";

function App() {
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [message, setMessage] = useState("");
  const [answer, setAnswer] = useState("");

  async function load() {
    const [beneficiaryResponse, transferResponse] = await Promise.all([
      fetch(`${gateway}/BENEFICIARIES-SERVICE/queries/beneficiaries`),
      fetch(`${gateway}/TRANSFERS-SERVICE/queries/transfers`)
    ]);
    if (beneficiaryResponse.ok) setBeneficiaries(await beneficiaryResponse.json());
    if (transferResponse.ok) setTransfers(await transferResponse.json());
  }

  useEffect(() => { load(); }, []);

  return (
    <main>
      <h1>ENSET Distributed Banking POC</h1>
      <section>
        <h2>Bénéficiaires</h2>
        {beneficiaries.length === 0 ? <p>Aucun bénéficiaire.</p> : <ul>{beneficiaries.map((item) => <li key={item.beneficiaryId}>{item.nom} {item.prenom} — {item.rib}</li>)}</ul>}
      </section>
      <section>
        <h2>Virements</h2>
        {transfers.length === 0 ? <p>Aucun virement.</p> : <ul>{transfers.map((item) => <li key={item.transferId}>{item.amount} DH — {item.status}</li>)}</ul>}
      </section>
      <section>
        <h2>Assistant</h2>
        <form onSubmit={async (event) => {
          event.preventDefault();
          const response = await fetch(`${gateway}/CHATBOT-SERVICE/chat`, {
            method: "POST", headers: {"Content-Type": "application/json"},
            body: JSON.stringify({message})
          });
          setAnswer(response.ok ? JSON.stringify(await response.json()) : "Assistant indisponible");
        }}>
          <input value={message} onChange={(event) => setMessage(event.target.value)} placeholder="Liste les virements" />
          <button>Envoyer</button>
        </form>
        {answer && <pre>{answer}</pre>}
      </section>
      <button onClick={load}>Actualiser</button>
    </main>
  );
}

createRoot(document.getElementById("root")).render(<App />);

import { useEffect, useState, type ReactNode } from "react";
import { createRoot } from "react-dom/client";
import { acirrado, placarValido, type Linha, type Partida } from "./rules";
import { api, sair } from "./api";
import { Conta, Form, type Atleta, type Dados, type Nova } from "./Conta";
import { Logo } from "./Logo";
import "./index.css";

const titulo = "font-display text-[28px] md:text-[40px]";
const card = "bg-surface rounded-card border-2 border-ink/20 p-4";
const botao = "h-13 rounded-button bg-primary px-5 font-semibold text-ocean disabled:opacity-50 cursor-pointer";
const data = (d: string) => d.split("-").reverse().join("/");
const sinal = (n: number) => (n > 0 ? `+${n}` : n < 0 ? `−${-n}` : "0");

function Dupla({ nomes }: { nomes: string[] }) {
  return (
    <div className="flex flex-col items-center gap-1 min-w-0">
      <div className="flex">{nomes.map((n, i) => (
        <span key={n} className={`grid size-12 place-items-center rounded-full border-2 border-surface bg-ink font-display text-surface ${i ? "-ml-3.5" : ""}`}>{n[0]}</span>
      ))}</div>
      <span className="text-sm font-semibold text-center">{nomes.join(" e ")}</span>
    </div>
  );
}

function Jogo({ p }: { p: Partida }) {
  return (
    <article className={card}>
      <header className="flex justify-between text-sm font-semibold text-muted">
        <span>{data(p.data)}, até {p.tipo}</span>
        {acirrado(p) && <span className="rounded-full bg-primary px-2 text-ocean">Acirrado</span>}
      </header>
      <p className="my-2 text-center font-display text-[56px] md:text-[80px] tabular-nums">{p.pa} × {p.pb}</p>
      <div className="grid grid-cols-2 gap-2">
        {[p.a, p.b].map((d, i) => {
          const venceu = i === 0 ? p.pa > p.pb : p.pb > p.pa;
          return <div key={i} className="text-center"><Dupla nomes={d} />
            <strong className={`mt-1 inline-block rounded-button px-3 py-1 text-surface ${venceu ? "bg-win" : "bg-loss"}`}>{venceu ? "Vitória" : "Derrota"}</strong></div>;
        })}
      </div>
    </article>
  );
}

function Tabela({ linhas }: { linhas: Linha[] }) {
  return (
    <table className={`${card} w-full text-left text-sm tabular-nums`}>
      <thead className="text-muted"><tr>
        <th className="p-2">#</th><th>Nome</th><th>V-D</th><th>Saldo</th><th className="hidden md:table-cell">Aprov.</th>
      </tr></thead>
      <tbody>{linhas.map((l, i) => (
        <tr key={l.nome}>
          <td className="p-2">{i === 0 ? "👑" : i + 1}</td><td className="font-semibold">{l.nome}</td><td>{l.v}-{l.d}</td>
          <td className={l.saldo >= 0 ? "text-win" : "text-loss"}>{sinal(l.saldo)}</td>
          <td className="hidden md:table-cell">{l.aprov}%</td>
        </tr>
      ))}</tbody>
    </table>
  );
}

function Registrar({ atletas, salvar }: { atletas: Atleta[]; salvar: (n: Nova) => Promise<void> }) {
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);
  const confirmar = async () => {
    setEnviando(true); setErro("");
    const [a1, a2, b1, b2] = j.map(Number);
    try {
      await salvar({ dataJogo: dia, tipoPlacar: tipo, duplaA: { jogador1Id: a1, jogador2Id: a2 }, duplaB: { jogador1Id: b1, jogador2Id: b2 }, placarA: pts[0], placarB: pts[1] });
      location.hash = "inicio";
    } catch (e) { setErro((e as Error).message); setEnviando(false); }
  };
  const [dia, setDia] = useState(new Date().toLocaleDateString("sv-SE"));
  const [tipo, setTipo] = useState<Partida["tipo"]>(21);
  const [j, setJ] = useState(["", "", "", ""]);
  const [pts, setPts] = useState([0, 0]);
  const duplasOk = j.every(Boolean) && new Set(j).size === 4;
  const placarOk = placarValido(tipo, pts[0], pts[1]);
  const campo = "h-11 w-full rounded-button bg-background px-2";
  return (
    <div className={`${card} flex max-w-xl flex-col gap-4`}>
      <label className="text-sm font-semibold">Data<input type="date" className={campo} value={dia} onChange={e => setDia(e.target.value)} /></label>
      <div className="flex gap-2" role="group" aria-label="Tipo de placar">{([10, 15, 21] as const).map(t => (
        <button key={t} aria-pressed={tipo === t} onClick={() => { setTipo(t); if (Math.max(...pts) > t) setPts([0, 0]); }} className={`h-11 flex-1 rounded-button font-semibold ${tipo === t ? "bg-ink text-surface" : "bg-background"}`}>{t} pontos</button>
      ))}</div>
      <div className="grid grid-cols-2 gap-3">{[0, 1].map(lado => (
        <fieldset key={lado} className="flex min-w-0 flex-col gap-2">
          <legend className="font-display text-xl">Dupla {lado ? "B" : "A"}</legend>
          {[0, 1].map(k => {
            const i = lado * 2 + k;
            return <select key={k} aria-label={`Jogador ${k + 1}`} className={campo} value={j[i]} onChange={e => setJ(j.map((v, x) => (x === i ? e.target.value : v)))}>
              <option value="">Escolher</option>
              {atletas.map(({ userId, nome }) => <option key={userId} value={userId} disabled={j.includes(String(userId)) && j[i] !== String(userId)}>{nome}</option>)}
            </select>;
          })}
          <output className="text-center font-display text-[56px] tabular-nums">{pts[lado]}</output>
          <button className={botao} disabled={pts[lado] >= (pts[1 - lado] === tipo ? tipo - 1 : tipo)}
            onClick={() => setPts(pts.map((v, x) => (x === lado ? v + 1 : v)))}>+1 ponto</button>
          <button className="h-11 rounded-button bg-background" onClick={() => setPts(pts.map((v, x) => (x === lado ? Math.max(v - 1, 0) : v)))}>−1</button>
        </fieldset>
      ))}</div>
      <p className="text-sm text-muted" role="status">{!duplasOk ? "Escolha quatro jogadores." : !placarOk ? `Jogo até ${tipo}: o vencedor precisa marcar ${tipo} pontos.` : !dia ? "Informe a data." : "Tudo certo para confirmar."}</p>
      {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
      <button className={botao} disabled={!duplasOk || !placarOk || !dia || enviando} onClick={confirmar}>Confirmar partida</button>
    </div>
  );
}

const TELAS = { inicio: "Início", registrar: "Registrar", ranking: "Ranking", perfil: "Perfil" } as const;
type Tela = keyof typeof TELAS;
const ler = (): Tela => (location.hash.slice(1) in TELAS ? (location.hash.slice(1) as Tela) : "inicio");

function App({ atletas: pessoas, partidas, duplas, individuais, reis, lavada, registrar, circulo, voltar, eu: conta, atualizar }: Dados) {
  const [tela, setTela] = useState<Tela>(ler);
  useEffect(() => {
    const f = () => setTela(ler());
    addEventListener("hashchange", f);
    return () => removeEventListener("hashchange", f);
  }, []);
  const recentes = [...partidas].sort((a, b) => b.data.localeCompare(a.data) || b.id - a.id);
  const lider = duplas[0];
  const eu = individuais.find(a => a.id === conta.id);

  const telas: Record<Tela, ReactNode> = {
    inicio: <>
      <div className="flex flex-col items-center gap-1 rounded-card border-2 border-ink/20 bg-surface p-5 text-center">
        <Logo className="raio text-6xl" />
        <p className="font-display text-2xl">Todo ponto conta.</p>
        <p>Sua areia. Seu círculo. Seu ranking.</p>
        <p className="font-semibold text-muted">🏐 {circulo}</p>
      </div>
      <div className="grid grid-cols-3 gap-2 text-center">{([["Partidas", partidas.length], ["Duplas", duplas.length], ["Atletas", pessoas.length]] as const).map(([r, n]) => (
        <p key={r} className={card}><strong className="block font-display text-3xl tabular-nums">{n}</strong>{r}</p>))}</div>
      {lider ? <div className="rounded-card bg-ocean p-4 text-sand"><span className="text-crown">👑 Líderes</span>
        <p className="font-display text-2xl">{lider.nome}</p><p className="tabular-nums">{lider.v} V, {lider.d} D, {lider.aprov}%</p></div>
        : <p className={card}>Nenhuma partida ainda. Registre a primeira.</p>}
      <a href="#registrar" className={`${botao} grid place-items-center`}>Registrar partida</a>
      <div className="grid gap-4 md:grid-cols-2">{recentes.slice(0, 4).map(p => <Jogo key={p.id} p={p} />)}</div>
    </>,
    registrar: <Registrar atletas={pessoas} salvar={registrar} />,
    ranking: <div className="grid gap-4 lg:grid-cols-2">
      <section><h2 className="font-display text-xl">Duplas</h2><Tabela linhas={duplas} /></section>
      <section><h2 className="font-display text-xl">Atletas</h2><Tabela linhas={individuais} /></section>
    </div>,
    perfil: <>
      <p className="font-display text-2xl">{conta.nome}</p>
      {eu && <p className={`${card} tabular-nums`}>{eu.v} V, {eu.d} D, saldo {sinal(eu.saldo)}, sequência {eu.seq}</p>}
      <div className="grid gap-4 md:grid-cols-2">
        {reis && <p className={card}>🔥 Reis da Emoção: <strong>{reis}</strong></p>}
        {lavada && <p className={card}>🧹 Maior Lavada: <strong>{lavada.pa} × {lavada.pb}</strong> em {data(lavada.data)}</p>}
        {recentes.filter(p => [...p.a, ...p.b].includes(conta.nome)).map(p => <Jogo key={p.id} p={p} />)}
      </div>
      <section className={card}><h2 className="mb-2 font-display text-xl">Meus dados</h2>
        <Form acao="Salvar dados" campos={[["nome", "Nome", "text", conta.nome], ["email", "E-mail", "email", conta.email],
          ["dataNascimento", "Data de nascimento", "date", conta.dataNascimento], ["alturaCm", "Altura em cm", "number", String(conta.alturaCm)]]}
          enviar={async v => { await api("/users/me", { ...v, alturaCm: Number(v.alturaCm) }, "PUT"); await atualizar(); }} /></section>
      <section className={card}><h2 className="mb-2 font-display text-xl">Trocar senha</h2>
        <Form acao="Salvar nova senha" campos={[["senhaAtual", "Senha atual", "password"], ["novaSenha", "Nova senha (mínimo 8 caracteres)", "password"]]}
          enviar={v => api("/users/me/password", v, "PUT")} /></section>
      <button className="min-h-13 w-full rounded-button border-2 border-ink font-semibold" onClick={sair}>Sair da conta</button>
    </>,
  };

  return (
    <div className="md:flex">
      <nav className="fixed inset-x-0 bottom-0 z-10 flex gap-1 bg-surface p-2 pb-[max(.5rem,env(safe-area-inset-bottom))] md:sticky md:top-0 md:h-dvh md:w-28 md:flex-col lg:w-56">
        <div className="mb-4 hidden items-center gap-2 md:flex">
          <img src="/icon.svg" alt="" className="size-10" />
          <Logo className="hidden text-3xl lg:inline" />
        </div>
        {(Object.keys(TELAS) as Tela[]).map(t => (
          <a key={t} href={`#${t}`} aria-current={t === tela ? "page" : undefined}
            className={`grid min-h-11 flex-1 place-items-center rounded-button text-sm font-semibold md:flex-none ${t === tela ? "bg-primary text-ocean" : ""}`}>{TELAS[t]}</a>
        ))}
      </nav>
      <main className="mx-auto flex w-full min-w-0 max-w-[1200px] flex-col gap-4 p-4 pb-24 md:pb-4">
        <header className="flex items-center justify-between md:hidden"><Logo className="text-4xl" /><img src="/icon.svg" alt="" className="size-10" /></header>
        <div className="flex items-center gap-3">
          <button aria-label="Voltar" className="grid size-11 shrink-0 place-items-center rounded-button border-2 border-ink text-2xl"
            onClick={() => { if (tela === "inicio") voltar(); else location.hash = "inicio"; }}>←</button>
          <h1 className={titulo}>{TELAS[tela]}</h1>
        </div>
        {telas[tela]}
      </main>
    </div>
  );
}

createRoot(document.getElementById("root")!).render(<Conta>{d => <App {...d} />}</Conta>);

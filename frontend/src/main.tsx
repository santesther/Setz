import { useEffect, useState, type ReactNode } from "react";
import { createRoot } from "react-dom/client";
import { acirrado, placarValido, passo, ESPORTES, type Esporte, type Linha, type Partida } from "./rules";
import { Conta, type Atleta, type Dados, type Nova } from "./Conta";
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
                <span key={i} className={`grid place-items-center rounded-full border-2 border-surface bg-ink font-display text-surface ${nomes.length > 2 ? `size-8 text-sm ${i ? "-ml-2.5" : ""}` : `size-12 ${i ? "-ml-3.5" : ""}`}`}>{n[0]}</span>
            ))}</div>
            <span className="text-sm font-semibold text-center">{nomes.join(nomes.length > 2 ? ", " : " e ")}</span>
        </div>
    );
}

function Jogo({ p }: { p: Partida }) {
    return (
        <article className={card}>
            <header className="flex justify-between text-sm font-semibold text-muted">
                <span>{data(p.data)}</span>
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

function Registrar({ esporte, atletas, salvar }: { esporte: Esporte; atletas: Atleta[]; salvar: (n: Nova) => Promise<void> }) {
    const [erro, setErro] = useState("");
    const [enviando, setEnviando] = useState(false);
    const confirmar = async () => {
        setEnviando(true); setErro("");
        const ids = j.map(Number);
        try {
            await salvar({ dataJogo: dia, timeA: ids.slice(0, porTime), timeB: ids.slice(porTime), placarA: pts[0], placarB: pts[1] });
            location.hash = "inicio";
        } catch (e) { setErro((e as Error).message); setEnviando(false); }
    };
    const [dia, setDia] = useState(new Date().toLocaleDateString("sv-SE"));
    const { max, unidade, jogadores: porTime, passos } = ESPORTES[esporte];
    const [j, setJ] = useState<string[]>(Array(porTime * 2).fill(""));
    const [pts, setPts] = useState([0, 0]);
    const duplasOk = j.every(Boolean) && new Set(j).size === porTime * 2;
    const placarOk = placarValido(esporte, pts[0], pts[1]);
    const campo = "h-11 w-full rounded-button bg-background px-2";
    return (
        <div className={`${card} flex w-full max-w-xl flex-col gap-4 md:mx-auto`}>
        <label className="text-sm font-semibold">Data<input type="date" className={campo} value={dia} onChange={e => setDia(e.target.value)} /></label>
            <div className="grid grid-cols-2 gap-3">{[0, 1].map(lado => (
                <fieldset key={lado} className="flex min-w-0 flex-col gap-2">
                    <legend className="font-display text-xl">{porTime > 2 ? "Time" : "Dupla"} {lado ? "B" : "A"}</legend>
                    {Array.from({ length: porTime }, (_, k) => {
                        const i = lado * porTime + k;
                        return <select key={k} aria-label={`Jogador ${k + 1}`} className={campo} value={j[i]} onChange={e => setJ(j.map((v, x) => (x === i ? e.target.value : v)))}>
                            <option value="">Escolher</option>
                            {atletas.map(({ userId, nome }) => <option key={userId} value={userId} disabled={j.includes(String(userId)) && j[i] !== String(userId)}>{nome}</option>)}
                        </select>;
                    })}
                    <input type="number" inputMode="numeric" min={0} max={max} readOnly={!!passos} aria-label={`Placar do lado ${lado ? "B" : "A"}`} value={pts[lado]}
                           className="w-full min-w-0 bg-transparent text-center font-display text-[56px] tabular-nums" onFocus={e => e.target.select()}
                           onChange={e => setPts(pts.map((v, x) => (x === lado ? Math.min(Math.max(Math.trunc(Number(e.target.value)) || 0, 0), max) : v)))} />
                    <button className={botao} disabled={pts[lado] >= max}
                            onClick={() => setPts(pts.map((v, x) => (x === lado ? passo(esporte, v, 1) : v)))}>+1 {unidade}</button>
                    <button className="h-11 rounded-button bg-background" onClick={() => setPts(pts.map((v, x) => (x === lado ? passo(esporte, v, -1) : v)))}>−1</button>
                </fieldset>
            ))}</div>
            <p className="text-sm text-muted" role="status">{!duplasOk ? atletas.length < porTime * 2 ? `O círculo precisa de pelo menos ${porTime * 2} pessoas.` : `Escolha ${porTime * 2} jogadores.` : !placarOk ? `Informe o placar em ${unidade}s, sem empate.` : !dia ? "Informe a data." : "Tudo certo para confirmar."}</p>
            {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
            <button className={botao} disabled={!duplasOk || !placarOk || !dia || enviando} onClick={confirmar}>Confirmar partida</button>
        </div>
    );
}

const TELAS = { inicio:  "Resumo", registrar: "Registrar", ranking: "Ranking" } as const;
type Tela = keyof typeof TELAS;
const ler = (): Tela => (location.hash.slice(1) in TELAS ? (location.hash.slice(1) as Tela) : "inicio");

function App({ atletas: pessoas, partidas, duplas, individuais, reis, lavada, registrar, circulo, topo, esporte, voltar }: Dados) {
    const [tela, setTela] = useState<Tela>(ler);
    useEffect(() => {
        const f = () => setTela(ler());
        addEventListener("hashchange", f);
        return () => removeEventListener("hashchange", f);
    }, []);
    const recentes = [...partidas].sort((a, b) => b.data.localeCompare(a.data) || b.id - a.id);
    const lider = duplas[0];

    const telas: Record<Tela, ReactNode> = {
        inicio: <>
            <div className="flex flex-col items-center gap-1 rounded-card border-2 border-ink/20 bg-surface p-5 text-center">
                <Logo className="raio text-6xl" />
                <p className="font-display text-2xl">Todo ponto conta.</p>
                <p>Sua areia. Seu círculo. Seu ranking.</p>
                <p className="font-semibold text-muted">{ESPORTES[esporte].icone} {circulo}</p>
            </div>
            <div className="grid grid-cols-3 gap-2 text-center">{([["Partidas", partidas.length], [ESPORTES[esporte].jogadores > 2 ? "Times" : "Duplas", duplas.length], ["Atletas", pessoas.length]] as const).map(([r, n]) => (
                <p key={r} className={card}><strong className="block font-display text-3xl tabular-nums">{n}</strong>{r}</p>))}</div>
            {lider ? <div className="rounded-card bg-ocean p-4 text-sand"><span className="text-crown">👑 Líderes</span>
                    <p className="font-display text-2xl">{lider.nome}</p><p className="tabular-nums">{lider.v} V, {lider.d} D, {lider.aprov}%</p></div>
                : <p className={card}>Nenhuma partida ainda. Registre a primeira.</p>}
            <a href="#registrar" className={`${botao} grid place-items-center`}>Registrar partida</a>
            <div className="grid gap-4 md:grid-cols-2">{recentes.slice(0, 4).map(p => <Jogo key={p.id} p={p} />)}</div>
        </>,
        registrar: <Registrar esporte={esporte} atletas={pessoas} salvar={registrar} />,
        ranking: <div className="grid gap-4 lg:grid-cols-2">
            <section><h2 className="font-display text-xl">{ESPORTES[esporte].jogadores > 2 ? "Times" : "Duplas"}</h2><Tabela linhas={duplas} /></section>
            <section><h2 className="font-display text-xl">Atletas</h2><Tabela linhas={individuais} /></section>
            {reis && <p className={card}>🔥 Reis da Emoção: <strong>{reis}</strong></p>}
            {lavada && <p className={card}>🧹 Maior Lavada: <strong>{lavada.pa} × {lavada.pb}</strong> em {data(lavada.data)}</p>}
        </div>,
    };

    return (
        <main className="mx-auto flex w-full min-w-0 max-w-[1200px] flex-col gap-4 p-4">
            <header className="flex items-center justify-between md:hidden"><Logo className="text-4xl" /><img src="/icon.svg" alt="" className="size-10" /></header>
            <div className="mx-auto flex w-full max-w-md flex-col gap-2">{topo}</div>
            <div className="flex items-center gap-3">
                <button aria-label="Voltar" className="grid size-11 shrink-0 place-items-center rounded-button border-2 border-ink text-2xl"
                        onClick={() => { if (tela === "inicio") voltar(); else location.hash = "inicio"; }}>←</button>
                <h1 className={`${titulo} min-w-0 break-words`}>{tela === "inicio" ? circulo : TELAS[tela]}</h1>
            </div>
            <nav aria-label="Círculo" className="flex gap-1 rounded-card border-2 border-ink/20 bg-surface p-1">
                {(Object.keys(TELAS) as Tela[]).map(t => (
                    <a key={t} href={`#${t}`} aria-current={t === tela ? "page" : undefined}
                       className={`grid min-h-11 flex-1 place-items-center rounded-button text-sm font-semibold ${t === tela ? "bg-ink text-surface" : ""}`}>{TELAS[t]}</a>
                ))}
            </nav>
            {telas[tela]}
        </main>
    );
}

createRoot(document.getElementById("root")!).render(<Conta>{d => <App {...d} />}</Conta>);
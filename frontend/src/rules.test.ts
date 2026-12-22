import { expect, test } from "vitest";
import { placarValido, ranking } from "./rules";

test("placar não passa do alvo", () => {
  expect(placarValido(15, 15, 14)).toBe(true);
  expect(placarValido(15, 17, 15)).toBe(false);
  expect(placarValido(15, 12, 10)).toBe(false);
});
test("dupla independe da ordem", () => {
  const r = ranking([
    { id: 1, data: "2026-12-20", tipo: 21, a: ["Ana", "Bia"], b: ["Caio", "Davi"], pa: 21, pb: 19 },
    { id: 2, data: "2026-12-20", tipo: 10, a: ["Bia", "Ana"], b: ["Caio", "Davi"], pa: 10, pb: 4 },
  ], "dupla");
  expect(r[0]).toMatchObject({ nome: "Ana / Bia", v: 2, saldo: 8, aprov: 100, seq: "2V" });
});

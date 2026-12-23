import { expect, test } from "vitest";
import { placarValido, ranking } from "./rules";

test("placar respeita o máximo e não aceita empate", () => {
  expect(placarValido("VOLEI", 25, 23)).toBe(true);
  expect(placarValido("VOLEI", 26, 24)).toBe(false);
  expect(placarValido("FUTSAL", 2, 2)).toBe(false);
});
test("dupla independe da ordem", () => {
  const r = ranking([
    { id: 1, data: "2026-12-20", a: ["Ana", "Bia"], b: ["Caio", "Davi"], pa: 21, pb: 19 },
    { id: 2, data: "2026-12-20", a: ["Bia", "Ana"], b: ["Caio", "Davi"], pa: 10, pb: 4 },
  ], "dupla");
  expect(r[0]).toMatchObject({ nome: "Ana / Bia", v: 2, saldo: 8, aprov: 100, seq: "2V" });
});

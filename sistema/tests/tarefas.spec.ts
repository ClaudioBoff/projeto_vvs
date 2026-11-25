import { expect, test } from '@playwright/test';

test.describe.configure({ mode: 'serial' });

test('fluxo principal de uma tarefa', async ({ request }) => {
  const criada = await request.post('/tarefas', {
    data: { titulo: 'Estudar VVS', descricao: 'Plano de teste' },
  });
  expect(criada.status()).toBe(201);
  const corpo = await criada.json();
  expect(corpo.status).toBe('PENDENTE');
  expect(corpo.titulo).toBe('Estudar VVS');
  const id = corpo.id as string;
  expect(criada.headers().location).toContain(`/tarefas/${id}`);

  const lista = await request.get('/tarefas');
  expect(lista.ok()).toBeTruthy();
  const todas = (await lista.json()) as { id: string }[];
  expect(todas.map((item) => item.id)).toContain(id);

  const buscada = await request.get(`/tarefas/${id}`);
  expect(buscada.status()).toBe(200);
  expect((await buscada.json()).titulo).toBe('Estudar VVS');

  const alterada = await request.put(`/tarefas/${id}`, {
    data: { titulo: 'Estudar Quarkus', descricao: 'API' },
  });
  expect(alterada.status()).toBe(200);
  const depois = await alterada.json();
  expect(depois.id).toBe(id);
  expect(depois.titulo).toBe('Estudar Quarkus');
  expect(depois.status).toBe('PENDENTE');

  const concluida = await request.post(`/tarefas/${id}/concluir`);
  expect(concluida.status()).toBe(200);
  expect((await concluida.json()).status).toBe('CONCLUIDA');

  const soConcluidas = await request.get('/tarefas?status=CONCLUIDA');
  expect(soConcluidas.status()).toBe(200);
  const idsConcluidas = ((await soConcluidas.json()) as { id: string }[]).map((item) => item.id);
  expect(idsConcluidas).toContain(id);

  const soPendentes = await request.get('/tarefas?status=PENDENTE');
  expect(soPendentes.status()).toBe(200);
  const idsPendentes = ((await soPendentes.json()) as { id: string }[]).map((item) => item.id);
  expect(idsPendentes).not.toContain(id);

  const exclusao = await request.delete(`/tarefas/${id}`);
  expect(exclusao.status()).toBe(204);
  expect((await request.get(`/tarefas/${id}`)).status()).toBe(404);
});

test('fluxos alternativos de validação e recurso ausente', async ({ request }) => {
  const semTitulo = await request.post('/tarefas', {
    data: { titulo: '   ', descricao: 'x' },
  });
  expect(semTitulo.status()).toBe(400);
  expect((await semTitulo.json()).mensagem).toBe('Título é obrigatório.');

  const statusRuim = await request.get('/tarefas?status=ABERTA');
  expect(statusRuim.status()).toBe(400);
  expect((await statusRuim.json()).mensagem).toBe('Status inválido.');

  const inexistente = '00000000-0000-0000-0000-000000000000';
  expect((await request.get(`/tarefas/${inexistente}`)).status()).toBe(404);
  expect((await request.put(`/tarefas/${inexistente}`, {
    data: { titulo: 'Nova', descricao: null },
  })).status()).toBe(404);
  expect((await request.delete(`/tarefas/${inexistente}`)).status()).toBe(404);
  expect((await request.post(`/tarefas/${inexistente}/concluir`)).status()).toBe(404);

  const criada = await request.post('/tarefas', {
    data: { titulo: 'Concluir duas vezes', descricao: null },
  });
  expect(criada.status()).toBe(201);
  const id = (await criada.json()).id as string;
  expect((await request.post(`/tarefas/${id}/concluir`)).status()).toBe(200);
  const conflito = await request.post(`/tarefas/${id}/concluir`);
  expect(conflito.status()).toBe(409);
  expect((await conflito.json()).mensagem).toBe('Tarefa já está concluída.');
  expect((await request.delete(`/tarefas/${id}`)).status()).toBe(204);
});

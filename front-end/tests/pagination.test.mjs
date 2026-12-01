import test from 'node:test';
import assert from 'node:assert/strict';
import { getPagination } from '../src/lib/pagination.ts';

test('empty results have a valid first page and zero range', () => {
  assert.deepEqual(getPagination(5, 10, 0), { currentPage: 1, totalPages: 1, pages: [1], start: 0, end: 0 });
});
test('clamps the page after filtering or changing page size', () => {
  const result = getPagination(12, 10, 23);
  assert.equal(result.currentPage, 3);
  assert.equal(result.start, 21);
  assert.equal(result.end, 23);
});
test('large inventories keep first, current and last pages with gaps', () => {
  assert.deepEqual(getPagination(50, 10, 1000).pages, [1, '…', 49, 50, 51, '…', 100]);
});
test('every result is covered exactly once across page boundaries', () => {
  for (const total of [1, 10, 11, 100, 137]) {
    for (const size of [10, 20, 50]) {
      const items = [];
      for (let page = 1; page <= Math.ceil(total / size); page++) {
        const { start, end } = getPagination(page, size, total);
        for (let item = start; item <= end; item++) items.push(item);
      }
      assert.deepEqual(items, Array.from({ length: total }, (_, i) => i + 1));
    }
  }
});

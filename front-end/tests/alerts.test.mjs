import test from 'node:test';
import assert from 'node:assert/strict';
import { findNewAlerts, alertTime, alertTitle, groupAlertFeed, reducePlotSamples } from '../src/lib/alerts.ts';

test('polling identifies only new IDs, not status changes or duplicate pages', () => {
 const known = new Set(['old']);
 const batch = [{ id: 'new', status: 'ACTIVE' }, { id: 'old', status: 'RESOLVED' }, { id: 'new', status: 'ACTIVE' }];
 assert.deepEqual(findNewAlerts(batch, known).map(item => item.id), ['new']);
 assert.equal(known.size, 1);
});
test('unchanged poll produces no new notifications', () => {
 assert.deepEqual(findNewAlerts([{ id: 'old' }], new Set(['old'])), []);
});
test('alert title identifies the parameter and threshold direction', () => {
 assert.equal(alertTitle({ alertType: 'ABOVE_MAX', parameter: 'TEMPERATURE' }), 'Nhiệt độ vượt ngưỡng tối đa');
 assert.equal(alertTitle({ alertType: 'BELOW_MIN', parameter: 'SOIL_MOISTURE' }), 'Độ ẩm đất dưới ngưỡng tối thiểu');
});
test('Vietnam timestamps produce the same output regardless of their ISO representation', () => {
 assert.equal(alertTime('2026-11-18T06:00:00'), alertTime('2026-11-17T23:00:00Z'));
 assert.equal(alertTime('2026-11-18 06:00:00'), alertTime('2026-11-18T06:00:00+07:00'));
 assert.equal(alertTime(undefined), 'Chưa ghi nhận');
});

test('notification feed clusters episodes by device while keeping the latest first', () => {
 const groups = groupAlertFeed([{ id: 'new', deviceId: 'd1' }, { id: 'other', deviceId: 'd2' }, { id: 'old', deviceId: 'd1' }]);
 assert.equal(groups.length, 2);
 assert.equal(groups[0].latest.id, 'new');
 assert.deepEqual(groups[0].items.map(item => item.id), ['new', 'old']);
});
test('large plots retain first/last samples and extreme peaks within a bounded size', () => {
 const samples = Array.from({ length: 10000 }, (_, i) => ({ x: i, y: Math.sin(i) }));
 samples[1234].y = 1000; samples[5678].y = -1000;
 const reduced = reducePlotSamples(samples, 600);
 assert.ok(reduced.length <= 600);
 assert.equal(reduced[0], samples[0]);
 assert.equal(reduced.at(-1), samples.at(-1));
 assert.ok(reduced.includes(samples[1234]) && reduced.includes(samples[5678]));
 assert.ok(reduced.every((point, i) => !i || point.x > reduced[i - 1].x));
});

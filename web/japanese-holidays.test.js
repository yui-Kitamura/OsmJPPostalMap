const assert = require('node:assert/strict');
const test = require('node:test');

const japaneseHolidays = require('./japanese-holidays.js');

test('parses valid holiday date keys and ignores invalid keys', () => {
    assert.deepEqual(
        [...japaneseHolidays.parseCalendar({ '2027-01-01': '元日', '2027-02-30': 'invalid', invalid: 'invalid' })],
        ['2027-01-01']
    );
    assert.equal(japaneseHolidays.parseCalendar({}), null);
    assert.equal(japaneseHolidays.parseCalendar([]), null);
});

test('returns unknown while no holiday calendar is available', () => {
    japaneseHolidays.clearCalendar();
    assert.equal(japaneseHolidays.isHoliday('2027-01-01'), null);
});

test('uses JST calendar dates across UTC midnight', () => {
    const beforeJstMidnight = new Date('2027-01-01T14:59:00Z');

    assert.deepEqual(japaneseHolidays.getJstParts(beforeJstMidnight), {
        year: 2027,
        month: 0,
        day: 1,
        dayOfWeek: 5,
        minutes: 23 * 60 + 59
    });
    assert.equal(japaneseHolidays.getDateKeyAtOffset(beforeJstMidnight, 1), '2027-01-02');
    assert.equal(japaneseHolidays.getJstDateTime(beforeJstMidnight, 1, 11 * 60 + 40).toISOString(), '2027-01-02T02:40:00.000Z');
});

test('checks current and future dates with the loaded holiday calendar', () => {
    assert.equal(japaneseHolidays.setCalendar({ '2027-01-01': '元日', '2027-01-11': '成人の日' }), true);
    assert.equal(japaneseHolidays.isHoliday('2027-01-01'), true);
    assert.equal(japaneseHolidays.isHoliday('2027-01-02'), false);
    assert.equal(japaneseHolidays.isHoliday(new Date('2027-01-10T15:00:00Z')), true);
});

test('loads holiday dates from a successful JSON response', async () => {
    const loaded = await japaneseHolidays.load(async url => {
        assert.equal(url, 'https://yui-kitamura.github.io/OsmJpPostalMapDataSource/master/holidays.json');
        return { ok: true, json: async () => ({ '2027-01-01': '元日' }) };
    });

    assert.equal(loaded, true);
    assert.equal(japaneseHolidays.isHoliday('2027-01-01'), true);
});

test('falls back to an unavailable calendar when loading fails', async () => {
    japaneseHolidays.setCalendar({ '2027-01-01': '元日' });
    const loaded = await japaneseHolidays.load(async () => { throw new Error('offline'); });

    assert.equal(loaded, false);
    assert.equal(japaneseHolidays.isHoliday('2027-01-01'), null);
});
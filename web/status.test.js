const assert = require('node:assert/strict');
const fs = require('node:fs');
const test = require('node:test');
const vm = require('node:vm');
const JapaneseHolidays = require('./japanese-holidays.js');

const script = fs.readFileSync(require.resolve('./script.js'), 'utf8');

function section(start, end) {
    const startIndex = script.indexOf(start);
    const endIndex = script.indexOf(end, startIndex);
    assert.ok(startIndex >= 0 && endIndex > startIndex);
    return script.slice(startIndex, endIndex);
}

const holidayCalendar = { '2027-01-01': '元日', '2027-01-11': '成人の日' };
JapaneseHolidays.setCalendar(holidayCalendar);

const sandbox = { JapaneseHolidays };
const { getPoiStatus, formatNextEvent, STATUS } = vm.runInNewContext([
    section('    const STATUS =', '    // --- State ---'),
    section('    function getPoiStatus(', '    // --- 4. UI Events & Animation ---'),
    section('    const DAY_LABELS =', '    function formatNextEvent('),
    section('    function formatNextEvent(', '    function renderWeeklyTable('),
    '({ getPoiStatus, formatNextEvent, STATUS })'
].join('\n'), sandbox);

function postBox(collectionTimes) {
    return { tags: { amenity: 'post_box', collection_times: collectionTimes } };
}

function postOffice(openingHours, limitedService) {
    return { tags: {
        amenity: 'post_office',
        opening_hours: openingHours,
        'opening_hours:limited_service': limitedService
    } };
}

function jstDate(value) {
    return new Date(`${value}+09:00`);
}

test('uses PH collection times on New Year holiday and Coming of Age Day', () => {
    const collectionTimes = 'Mo-Fr 10:30,12:45,16:55; Sa 11:40,13:50,17:10; Su 12:40,17:05; PH 11:40,17:05';

    for (const date of ['2027-01-01T12:00', '2027-01-11T12:00']) {
        const status = getPoiStatus(postBox(collectionTimes), jstDate(date));
        assert.equal(status.nextEvent.time, 17 * 60 + 5, date);
        assert.equal(status.nextEvent.dayOffset, 0, date);
    }
});

test('uses the following day PH schedule when searching beyond Sunday', () => {
    const collectionTimes = 'Mo-Fr 10:30,12:45,16:55; Sa 11:40,13:50,17:10; Su 12:40,17:05; PH 11:40,17:05';
    const status = getPoiStatus(postBox(collectionTimes), jstDate('2027-01-10T18:00'));

    assert.equal(status.nextEvent.time, 11 * 60 + 40);
    assert.equal(status.nextEvent.dayOffset, 1);
});

test('keeps weekday collection times on ordinary weekdays', () => {
    const collectionTimes = 'Mo-Fr 10:30,12:45,16:55; Sa 11:40,13:50,17:10; Su 12:40,17:05; PH 11:40,17:05';
    const status = getPoiStatus(postBox(collectionTimes), jstDate('2027-01-18T12:00'));

    assert.equal(status.nextEvent.time, 12 * 60 + 45);
    assert.equal(status.nextEvent.dayOffset, 0);
});

test('formats next-day event dates and countdowns using JST', () => {
    const message = formatNextEvent(
        { time: 11 * 60 + 40, dayOffset: 1, type: 'COLLECTION' },
        null,
        true,
        jstDate('2027-01-01T23:59')
    );

    assert.equal(message, '次回 明日 11:40 (11時間41分後)');
});

test('reports an undefined PH schedule as unknown instead of using the weekday', () => {
    const status = getPoiStatus(postBox('Mo-Fr 10:30,12:45; Sa 11:40; Su 12:40,17:05'), jstDate('2027-01-01T12:00'));

    assert.equal(status.label, STATUS.UNKNOWN.label);
});

test('reports an undefined PH schedule when the next event search reaches a holiday', () => {
    const collectionTimes = 'Mo-Fr 10:30,12:45; Sa 11:40; Su 12:40,17:05';
    const status = getPoiStatus(postBox(collectionTimes), jstDate('2027-01-10T18:00'));

    assert.equal(status.label, STATUS.UNKNOWN.label);
});

test('distinguishes an explicit PH off rule from an undefined PH schedule', () => {
    const status = getPoiStatus(postBox('Mo-Fr 10:30,12:45; Sa 11:40; Su 12:40,17:05; PH off'), jstDate('2027-01-01T12:00'));

    assert.equal(status.label, STATUS.CLOSED.label);
    assert.equal(status.nextEvent.time, 11 * 60 + 40);
    assert.equal(status.nextEvent.dayOffset, 1);
});

test('falls back to weekday schedules when the holiday calendar is unavailable', () => {
    JapaneseHolidays.clearCalendar();
    try {
        const status = getPoiStatus(postBox('Mo-Fr 10:30,12:45; PH 11:40,17:05'), jstDate('2027-01-01T12:00'));
        assert.equal(status.nextEvent.time, 12 * 60 + 45);
        assert.equal(status.nextEvent.dayOffset, 0);
    } finally {
        JapaneseHolidays.setCalendar(holidayCalendar);
    }
});

test('uses PH opening hours and limited-service hours for post offices', () => {
    const openingHours = 'Mo-Fr 09:00-12:00; Sa 09:00-12:00; Su 09:00-12:00; PH 11:40-17:05';
    const status = getPoiStatus(postOffice(openingHours), jstDate('2027-01-01T12:00'));
    assert.equal(status.nextEvent.type, 'CLOSE');
    assert.equal(status.nextEvent.time, 17 * 60 + 5);

    const limitedService = getPoiStatus(
        postOffice('Mo-Fr 09:00-11:00; PH off', 'PH 11:40-17:05'),
        jstDate('2027-01-01T12:00')
    );
    assert.equal(limitedService.nextEvent.type, 'CLOSE');
    assert.equal(limitedService.nextEvent.time, 17 * 60 + 5);
});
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

test('uses the App post-box label for collections within an hour and farther away', () => {
    for (const [time, expected] of [
        ['10:29', '次回 10:29'],
        ['10:30', '次回 10:30'],
        ['10:31', '次回 10:31']
    ]) {
        const status = getPoiStatus(postBox(`Tu ${time}`), jstDate('2027-01-19T09:30'));

        assert.equal(status.displayLabel, expected, time);
    }
});

test('uses the App post-box labels after the last collection and on a collection-free day', () => {
    const finished = getPoiStatus(postBox('Tu 09:00,10:00; We 11:00'), jstDate('2027-01-19T10:01'));
    assert.equal(finished.displayLabel, '本日の収集終了');

    const noCollection = getPoiStatus(postBox('Mo off; Tu 10:00'), jstDate('2027-01-18T09:00'));
    assert.equal(noCollection.displayLabel, '本日の収集なし');
});

test('uses the App post-box labels for undefined, missing, and unparseable schedules', () => {
    const holidayUnknown = getPoiStatus(
        postBox('Mo-Fr 10:30,12:45; Sa 11:40; Su 12:40,17:05'),
        jstDate('2027-01-01T12:00')
    );
    assert.equal(holidayUnknown.displayLabel, '祝日のため不明');

    const weekdayUnknown = getPoiStatus(postBox('We 12:00'), jstDate('2027-01-19T09:00'));
    assert.equal(weekdayUnknown.displayLabel, '本日のデータなし');

    assert.equal(getPoiStatus(postBox(null), jstDate('2027-01-19T09:00')).displayLabel, '不明');
    assert.equal(getPoiStatus(postBox('invalid'), jstDate('2027-01-19T09:00')).displayLabel, 'データ解釈エラー');
    assert.equal(getPoiStatus(postBox('Mo-Su off; PH off'), jstDate('2027-01-19T09:00')).displayLabel, 'データなし');

    const alwaysOpen = getPoiStatus(postBox('24/7'), jstDate('2027-01-19T09:00'));
    assert.equal(alwaysOpen.displayLabel, 'データ解釈エラー');
    assert.equal(alwaysOpen.label, STATUS.OPEN.label);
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

test('shows only the remaining time for today and retains the missed-collection details', () => {
    const message = formatNextEvent(
        { time: 10 * 60 + 30, dayOffset: 0, type: 'COLLECTION' },
        { time: 11 * 60, dayOffset: 0, type: 'COLLECTION' },
        true,
        jstDate('2027-01-19T09:30')
    );

    assert.equal(message, '1時間0分後\n逃した場合 本日 11:00 (1時間30分後)');
});

test('formats post-box events after tomorrow using the App day-of-month labels', () => {
    const message = formatNextEvent(
        { time: 11 * 60 + 40, dayOffset: 2, type: 'COLLECTION' },
        { time: 11 * 60 + 40, dayOffset: 3, type: 'COLLECTION' },
        true,
        jstDate('2027-01-19T10:00')
    );

    assert.equal(message, '次回 21日 11:40 (49時間40分後)\n逃した場合 22日 11:40 (73時間40分後)');
});

test('formats post-office next events as a countdown without repeating the event time', () => {
    const message = formatNextEvent(
        { time: 10 * 60, dayOffset: 0, type: 'CLOSE' },
        null,
        false,
        jstDate('2027-01-19T09:30')
    );

    assert.equal(message, '30分後');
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

test('uses App post-office labels before opening and while open, including near events', () => {
    const openingSoon = getPoiStatus(postOffice('Tu 10:00-12:00'), jstDate('2027-01-19T09:30'));
    assert.equal(openingSoon.label, STATUS.EVENT_SOON.label);
    assert.equal(openingSoon.nextEvent.type, 'OPEN');
    assert.equal(openingSoon.displayLabel, '営業開始前（10:00から）');

    const openingLater = getPoiStatus(postOffice('Tu 10:00-12:00'), jstDate('2027-01-19T08:59'));
    assert.equal(openingLater.displayLabel, '営業開始前（10:00から）');

    const closingSoon = getPoiStatus(postOffice('Tu 09:00-10:00'), jstDate('2027-01-19T09:30'));
    assert.equal(closingSoon.label, STATUS.EVENT_SOON.label);
    assert.equal(closingSoon.nextEvent.type, 'CLOSE');
    assert.equal(closingSoon.displayLabel, '営業中（10:00まで）');

    const open = getPoiStatus(postOffice('Tu 09:00-12:00'), jstDate('2027-01-19T09:30'));
    assert.equal(open.displayLabel, '営業中（12:00まで）');
});

test('uses App post-office labels during a break and after the last opening period', () => {
    const breakTime = getPoiStatus(
        postOffice('Tu 09:00-12:00,13:00-17:00'),
        jstDate('2027-01-19T12:30')
    );
    assert.equal(breakTime.displayLabel, '営業開始前（13:00から）');

    const finished = getPoiStatus(
        postOffice('Tu 09:00-12:00,13:00-17:00; We 09:00-12:00'),
        jstDate('2027-01-19T17:01')
    );
    assert.equal(finished.displayLabel, '本日は営業終了');
});

test('uses App post-office labels for closed, holiday, missing, and invalid schedules', () => {
    const closed = getPoiStatus(postOffice('Tu off; We 09:00-17:00'), jstDate('2027-01-19T09:00'));
    assert.equal(closed.displayLabel, '休業日');

    const holidayMissing = getPoiStatus(postOffice('Mo-Su 09:00-17:00'), jstDate('2027-01-01T12:00'));
    assert.equal(holidayMissing.displayLabel, '祝日データなし');

    const holidayOpen = getPoiStatus(postOffice('PH 11:00-17:00'), jstDate('2027-01-01T12:00'));
    assert.equal(holidayOpen.displayLabel, '営業中（17:00まで）');

    assert.equal(getPoiStatus(postOffice(null), jstDate('2027-01-19T09:00')).displayLabel, '不明');
    assert.equal(getPoiStatus(postOffice('invalid'), jstDate('2027-01-19T09:00')).displayLabel, 'データ解釈エラー');
    assert.equal(getPoiStatus(postOffice('24/7'), jstDate('2027-01-19T09:00')).displayLabel, '24時間営業');
});

test('uses the selected limited-service opening hours for post-office labels', () => {
    const limitedServiceOpen = getPoiStatus(
        postOffice('Tu off', 'Tu 09:00-12:00'),
        jstDate('2027-01-19T10:00')
    );
    assert.equal(limitedServiceOpen.nextEvent.type, 'CLOSE');
    assert.equal(limitedServiceOpen.displayLabel, '営業中（12:00まで）');

    const limitedServiceOpeningSoon = getPoiStatus(
        postOffice('Tu off', 'Tu 09:00-12:00'),
        jstDate('2027-01-19T08:30')
    );
    assert.equal(limitedServiceOpeningSoon.nextEvent.type, 'OPEN');
    assert.equal(limitedServiceOpeningSoon.displayLabel, '営業開始前（09:00から）');
});
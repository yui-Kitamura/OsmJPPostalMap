(function(root) {
    const HOLIDAY_DATA_URL = 'https://yui-kitamura.github.io/OsmJpPostalMapDataSource/master/holidays.json';
    const JST_OFFSET = 9 * 60 * 60 * 1000;
    let holidayDates = null;

    function getJstParts(date) {
        const jst = new Date(date.getTime() + JST_OFFSET);
        return {
            year: jst.getUTCFullYear(),
            month: jst.getUTCMonth(),
            day: jst.getUTCDate(),
            dayOfWeek: jst.getUTCDay(),
            minutes: jst.getUTCHours() * 60 + jst.getUTCMinutes()
        };
    }

    function getDateKeyAtOffset(date, dayOffset) {
        const parts = getJstParts(date);
        return new Date(Date.UTC(parts.year, parts.month, parts.day + dayOffset)).toISOString().slice(0, 10);
    }

    function getJstDateTime(date, dayOffset, minutes) {
        const [year, month, day] = getDateKeyAtOffset(date, dayOffset).split('-').map(Number);
        return new Date(Date.UTC(year, month - 1, day, Math.floor(minutes / 60), minutes % 60) - JST_OFFSET);
    }

    function parseCalendar(data) {
        if (!data || typeof data !== 'object' || Array.isArray(data)) return null;
        const dates = Object.keys(data).filter(date => {
            if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) return false;
            const parsedDate = new Date(`${date}T00:00:00Z`);
            return !isNaN(parsedDate.getTime()) && parsedDate.toISOString().slice(0, 10) === date;
        });
        return dates.length > 0 ? new Set(dates) : null;
    }

    function setCalendar(data) {
        holidayDates = parseCalendar(data);
        return holidayDates !== null;
    }

    function isHoliday(date) {
        if (holidayDates === null) return null;
        const dateKey = (typeof date === 'string') ? date : getDateKeyAtOffset(date, 0);
        return holidayDates.has(dateKey);
    }

    async function load(fetcher) {
        try {
            const response = await fetcher(HOLIDAY_DATA_URL);
            if (!response.ok) throw new Error(`Holiday calendar request failed: ${response.status}`);
            const data = await response.json();
            if (!setCalendar(data)) throw new Error('Holiday calendar response is invalid');
            return true;
        } catch (error) {
            holidayDates = null;
            return false;
        }
    }

    function clearCalendar() {
        holidayDates = null;
    }

    const japaneseHolidays = {
        getJstParts,
        getDateKeyAtOffset,
        getJstDateTime,
        parseCalendar,
        setCalendar,
        isHoliday,
        load,
        clearCalendar
    };

    if (typeof module !== 'undefined' && module.exports) {
        module.exports = japaneseHolidays;
    }
    if (root) {
        root.JapaneseHolidays = japaneseHolidays;
    }
})(typeof globalThis !== 'undefined' ? globalThis : this);
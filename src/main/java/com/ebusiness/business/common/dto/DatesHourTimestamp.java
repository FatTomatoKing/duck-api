package com.ebusiness.business.common.dto;

import com.ebusiness.util.DateUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.util.Date;

/**
 * @author suyh
 * @since 2025-06-05
 */
@NoArgsConstructor
@Data
public class DatesHourTimestamp extends DatesHourGroup {
    private Date dateBegin;
    private Date dateEnd;

    public static DatesHourTimestamp build(DatesHourGroup datesHourGroup) {
        DatesHourTimestamp datesHourTimestamp = new DatesHourTimestamp();
        datesHourTimestamp.setDates(datesHourGroup.getDates());
        datesHourTimestamp.setHour(datesHourGroup.getHour());

        long begin = DateUtils.convertTimestampBegin(datesHourGroup);
        long end = begin + Duration.ofHours(1L).toMillis();

        datesHourTimestamp.setDateBegin(new Date(begin));
        datesHourTimestamp.setDateEnd(new Date(end));
        return datesHourTimestamp;
    }
}

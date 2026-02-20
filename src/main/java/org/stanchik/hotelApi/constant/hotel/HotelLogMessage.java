package org.stanchik.hotelApi.constant.hotel;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HotelLogMessage {

    public static final String FETCH_ALL = "{log.hotel.fetched_all}";
    public static final String FETCH_BY_ID = "{log.hotel.fetched_with_id}";
    public static final String SEARCH = "{log.hotel.search}";
    public static final String CREATE = "{log.hotel.create}";
    public static final String CREATED_SUCCESS = "{log.hotel.created_success_prefix}";
    public static final String ADD_AMENITIES = "{log.hotel.add_amenities}";
    public static final String HISTOGRAM = "{log.hotel.histogram}";

}

package com.pluralsight.data;

import com.pluralsight.models.Menu;

public interface MenuDao {
    /** Loads everything currently for sale, with prices. */
    Menu getMenu();
}

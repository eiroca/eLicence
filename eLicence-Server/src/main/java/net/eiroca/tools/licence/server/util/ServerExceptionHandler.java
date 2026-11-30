/**
 *
 * Copyright (C) 1999-2026 Enrico Croce - AGPL >= 3.0
 *
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU Affero General Public License as published by the Free Software Foundation, either version 3
 * of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License along with this program.
 * If not, see <http://www.gnu.org/licenses/>.
 *
 **/
package net.eiroca.tools.licence.server.util;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;

public class ServerExceptionHandler implements ExceptionHandler<Exception> {

  @Override
  public void handle(final Exception e, final Context ctx) {
    ctx.status(500);
    ctx.result("Internal Server Error");
    e.printStackTrace();
  }

}

<%--

    SPDX-License-Identifier: Apache-2.0
    Copyright 2023-2026 Hazendaz
    See NOTICE and LICENSE-OpenSymphony for upstream portions.

--%>
<%!
  String dumpRequest(HttpServletRequest req) {
    return req.getRequestURI() + "|" + req.getQueryString();
  }
%>

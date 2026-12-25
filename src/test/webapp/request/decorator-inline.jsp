<%--

    SPDX-License-Identifier: Apache-2.0
    Copyright 2023-2026 Hazendaz
    See NOTICE and LICENSE-OpenSymphony for upstream portions.

--%>
<%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator" %>
<%@ include file="function.jsp"%>
<decorator:usePage id="p" />

decorator-panel.jsp, request: <%= dumpRequest(request) %>

decorator-panel.jsp, page.request: <%= dumpRequest(p.getRequest()) %>

<decorator:body />

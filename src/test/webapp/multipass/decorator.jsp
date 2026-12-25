<%--

    SPDX-License-Identifier: Apache-2.0
    Copyright 2023-2026 Hazendaz
    See NOTICE and LICENSE-OpenSymphony for upstream portions.

--%>
<%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator" %>
<html>
    <head>
        <title><decorator:title/></title>
    </head>
    <body>
        <!-- Decorator -->
        {<decorator:extractProperty property="div.c"/>}
        <hr/>
        <decorator:body/>
        <hr/>
        {<decorator:extractProperty property="div.a"/>}
        {<decorator:getProperty property="div.b"/>}
	</body>
</html>

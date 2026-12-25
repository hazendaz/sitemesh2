<%--

    SPDX-License-Identifier: Apache-2.0
    Copyright 2023-2026 Hazendaz
    See NOTICE and LICENSE-OpenSymphony for upstream portions.

--%>
<%@ taglib uri="http://www.opensymphony.com/sitemesh/decorator" prefix="decorator" %>

<p>
	<table width=250 border=0 cellpadding=0 cellspacing=0>
		<tr>
			<th class="panelTitle">
				<decorator:title default="Unknown panel" />
			</th>
		</tr>
		<tr>
			<td class="panelBody">
				<decorator:body />
			</td>
		</tr>
	</table>
</p>


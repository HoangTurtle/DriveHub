<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="route" required="true" %>
<%@ attribute name="icon" required="true" %>
<%@ attribute name="label" required="true" %>
<a class="nav-item ${active eq route ? 'active' : ''}" href="${app}/${route}" aria-label="${label}"
   aria-current="${active eq route ? 'page' : 'false'}" title="${label}">
  <i data-lucide="${icon}"></i><span>${label}</span>
</a>

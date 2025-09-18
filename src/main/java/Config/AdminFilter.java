package Config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import Entity.User;

@WebFilter("/admin/*")
public class AdminFilter implements Filter {
  @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp= (HttpServletResponse) response;

    User u = (User) req.getSession().getAttribute("AUTH_USER");
    if (u==null || u.getRoleId()==null || u.getRoleId().intValue()!=3) {
      resp.sendError(HttpServletResponse.SC_FORBIDDEN,"Admin only");
      return;
    }
    chain.doFilter(request, response);
  }
}

import { Link } from "react-router-dom";
import { ShieldAlert } from "lucide-react";

export default function AccessDenied() {
  return (
    <div className="content-stack">
      <section className="panel access-denied">
        <span className="access-denied-icon">
          <ShieldAlert size={26} />
        </span>
        <h2>You don’t have access to this page</h2>
        <p>
          Your account role does not include this area. If you need it, please
          ask your workspace administrator.
        </p>
        <Link to="/" className="primary-button">
          Back to dashboard
        </Link>
      </section>
    </div>
  );
}

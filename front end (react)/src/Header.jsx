

export function Header({title, visible, setVisible, displayClass}) {

  function handleClick(e) {
    e.preventDefault();
    setVisible(!visible);
  }

  return (
    <div className={displayClass} >
        <span><b>{title}</b></span>
        <span><a href="#" onClick={handleClick} >Show/hide</a></span>
    </div>
  );
}
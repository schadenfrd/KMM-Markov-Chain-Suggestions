import UIKit
import ComposeApp

// Placeholder controller that demonstrates the intended integration pattern.
class SuggestingTextViewController: UIViewController, UITextViewDelegate {
    let textView = UITextView()
    let bar = SuggestionBar()

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemBackground
        textView.delegate = self
        textView.font = .systemFont(ofSize: 16)
        view.addSubview(textView)
        textView.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            textView.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 16),
            textView.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -16),
            textView.topAnchor.constraint(equalTo: view.topAnchor, constant: 16),
            textView.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -16),
        ])
        textView.inputAccessoryView = bar
        bar.onTap = { [weak self] s in
            guard let tv = self?.textView else { return }
            if let range = tv.selectedTextRange {
                tv.replace(range, withText: s)
            } else {
                tv.insertText(s)
            }
        }
    }
}

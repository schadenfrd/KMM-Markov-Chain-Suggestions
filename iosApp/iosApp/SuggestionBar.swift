import UIKit

class SuggestionBar: UIView {
    var onTap: ((String) -> Void)?
    private var buttons: [UIButton] = []

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .secondarySystemBackground
        autoresizingMask = [.flexibleHeight, .flexibleWidth]
    }

    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func update(_ suggestions: [String]) {
        buttons.forEach { $0.removeFromSuperview() }
        buttons.removeAll()
        let stack = UIStackView()
        stack.axis = .horizontal
        stack.spacing = 8
        stack.alignment = .center
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)
        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 8),
            stack.trailingAnchor.constraint(lessThanOrEqualTo: trailingAnchor, constant: -8),
            stack.topAnchor.constraint(equalTo: topAnchor, constant: 6),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -6)
        ])
        for s in suggestions { 
            let b = UIButton(type: .system)
            b.setTitle(s, for: .normal)
            b.addTarget(self, action: #selector(tapAction(_:)), for: .touchUpInside)
            b.accessibilityLabel = s
            stack.addArrangedSubview(b)
            buttons.append(b)
        }
    }

    @objc private func tapAction(_ sender: UIButton) {
        onTap?(sender.accessibilityLabel ?? "")
    }
}

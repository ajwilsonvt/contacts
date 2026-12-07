(function () {
    'use strict';

    angular.module('contactsApp').controller('DuplicatesController', ['ContactsApi', function (ContactsApi) {
        var vm = this;
        vm.state = 'loading';
        vm.suggestions = [];

        vm.load = function () {
            ContactsApi.duplicates().then(function (suggestions) {
                vm.suggestions = suggestions;
                vm.state = suggestions.length ? 'ready' : 'empty';
            }, function (error) {
                vm.error = error.message;
                vm.state = 'error';
            });
        };

        vm.keepBoth = function (suggestion) {
            ContactsApi.dismiss(suggestion.first.id, suggestion.second.id).then(vm.load, function (error) {
                vm.error = error.message;
            });
        };

        vm.percent = function (score) {
            return Math.round(score * 100) + '%';
        };

        vm.load();
    }]);
}());
